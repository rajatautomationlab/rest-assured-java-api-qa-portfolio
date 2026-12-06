package com.portfolio.api.reporting;

import com.portfolio.api.constants.ApiEndpoints;
import io.qameta.allure.Allure;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.http.Headers;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

public final class AllureHttpFilter implements Filter {

    private static final Logger LOGGER = LoggerFactory.getLogger(AllureHttpFilter.class);
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final int MAX_BODY_SIZE = 16 * 1024;
    private static final Pattern BOOKING_ID_PATH = Pattern.compile(".*/booking/[0-9]+");
    private static final Set<String> MEDIA_TYPES = Set.of("application/json", "application/xml",
            "text/plain", "text/html", "text/xml", "application/octet-stream", "*/*");
    private static final Set<String> BOOKING_FIELDS = Set.of("bookingid", "booking", "firstname",
            "lastname", "totalprice", "depositpaid", "bookingdates", "additionalneeds", "checkin", "checkout");

    @Override
    public Response filter(FilterableRequestSpecification request, FilterableResponseSpecification responseSpec,
                           FilterContext context) {
        String route = safeRoute(request.getURI());
        long start = System.nanoTime();
        Response response;
        try {
            response = context.next(request, responseSpec);
        } catch (RuntimeException failure) {
            long duration = elapsedMillis(start);
            LOGGER.warn("event=http_transport_failed method={} route={} duration_ms={} exception_type={}",
                    request.getMethod(), route, duration, failure.getClass().getSimpleName());
            attach(request, route, null, failure, duration);
            throw failure;
        }
        long duration = elapsedMillis(start);
        LOGGER.debug("event=http_exchange method={} route={} status={} duration_ms={}",
                request.getMethod(), route, response.statusCode(), duration);
        attach(request, route, response, null, duration);
        return response;
    }

    private static void attach(FilterableRequestSpecification request, String route, Response response,
                               RuntimeException failure, long elapsedMillis) {
        if (Allure.getLifecycle().getCurrentTestCase().isEmpty()) {
            return;
        }
        try {
            StringBuilder exchange = new StringBuilder("Request: ")
                    .append(request.getMethod()).append(' ').append(route).append('\n');
            appendHeaders(exchange, request.getHeaders());
            if (request.getCookies().size() > 0 && !request.getHeaders().hasHeaderWithName("Cookie")) {
                exchange.append("Cookie: [redacted]\n");
            }
            exchange.append("Body: ").append(requestBody(request, route)).append("\n\n");

            if (response == null) {
                exchange.append("Transport failure: ").append(failure.getClass().getSimpleName()).append('\n');
            } else {
                exchange.append("Response status: ").append(response.statusCode()).append('\n');
                appendHeaders(exchange, response.getHeaders());
                exchange.append("Body: ").append(responseBody(response, route)).append('\n');
            }
            exchange.append("Elapsed: ").append(elapsedMillis).append(" ms\n");
            Allure.addAttachment("HTTP " + request.getMethod() + " " + route,
                    "text/plain", exchange.toString(), ".txt");
        } catch (RuntimeException reportingFailure) {
            LOGGER.warn("event=allure_attachment_failed exception_type={}",
                    reportingFailure.getClass().getSimpleName());
        }
    }

    private static void appendHeaders(StringBuilder exchange, Headers headers) {
        for (String name : new String[]{"Content-Type", "Accept"}) {
            if (headers.hasHeaderWithName(name)) {
                String type = mediaType(headers.getValue(name));
                exchange.append(name).append(": ")
                        .append(MEDIA_TYPES.contains(type) ? type : "[omitted]").append('\n');
            }
        }
        for (String name : new String[]{"Authorization", "Cookie", "Set-Cookie"}) {
            if (headers.hasHeaderWithName(name)) {
                exchange.append(name).append(": [redacted]\n");
            }
        }
    }

    private static String safeRoute(String url) {
        try {
            String path = URI.create(url).getPath();
            if (path != null) {
                if (path.endsWith(ApiEndpoints.AUTH)) {
                    return ApiEndpoints.AUTH;
                }
                if (path.endsWith(ApiEndpoints.PING)) {
                    return ApiEndpoints.PING;
                }
                if (path.endsWith(ApiEndpoints.BOOKING)) {
                    return ApiEndpoints.BOOKING;
                }
                if (BOOKING_ID_PATH.matcher(path).matches()) {
                    return ApiEndpoints.BOOKING_BY_ID;
                }
            }
        } catch (IllegalArgumentException ignored) {
            // The original URL is never copied into the report.
        }
        return "[route omitted]";
    }

    private static String requestBody(FilterableRequestSpecification request, String route) {
        Object body = request.getBody();
        if (ApiEndpoints.AUTH.equals(route)) {
            return "[redacted]";
        }
        if (body == null) {
            return "[empty]";
        }
        if (isBookingJson(route, request.getContentType()) && body instanceof String text) {
            return summarizeJson(text);
        }
        return "[omitted]";
    }

    private static String responseBody(Response response, String route) {
        if (ApiEndpoints.AUTH.equals(route)) {
            return "[redacted]";
        }
        if (!isBookingJson(route, response.getContentType())) {
            return "[omitted]";
        }
        byte[] body = response.asByteArray();
        if (body.length > MAX_BODY_SIZE) {
            return "[oversized JSON omitted]";
        }
        return summarizeJson(new String(body, StandardCharsets.UTF_8));
    }

    private static boolean isBookingJson(String route, String contentType) {
        return (ApiEndpoints.BOOKING.equals(route) || ApiEndpoints.BOOKING_BY_ID.equals(route))
                && "application/json".equals(mediaType(contentType));
    }

    private static String mediaType(String value) {
        return value == null ? "" : value.split(";", 2)[0].trim().toLowerCase(Locale.ROOT);
    }

    private static String summarizeJson(String text) {
        if (text.isBlank()) {
            return "[empty]";
        }
        if (text.length() > MAX_BODY_SIZE) {
            return "[oversized JSON omitted]";
        }
        JsonNode tree;
        try {
            tree = JSON.reader().with(tools.jackson.databind.DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                    .readTree(text);
        } catch (tools.jackson.core.JacksonException ignored) {
            return "[malformed JSON omitted]";
        }
        if (tree.isArray()) {
            return "JSON array (" + tree.size() + " entries)";
        }
        if (!tree.isObject()) {
            return "[JSON value omitted]";
        }
        StringBuilder fields = new StringBuilder("JSON object fields:");
        appendFieldTypes(fields, tree, "", 0);
        return fields.toString();
    }

    private static void appendFieldTypes(StringBuilder fields, JsonNode object, String prefix, int depth) {
        for (var field : object.properties()) {
            String key = field.getKey();
            if (BOOKING_FIELDS.contains(key)) {
                JsonNode value = field.getValue();
                fields.append("\n  ").append(prefix).append(key).append(": ").append(value.getNodeType());
                if (depth < 2 && value.isObject() && ("booking".equals(key) || "bookingdates".equals(key))) {
                    appendFieldTypes(fields, value, prefix + key + ".", depth + 1);
                }
            }
        }
    }

    private static long elapsedMillis(long start) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
    }
}
