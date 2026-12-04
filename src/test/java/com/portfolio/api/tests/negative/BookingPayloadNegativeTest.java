
package com.portfolio.api.tests.negative;

import com.portfolio.api.models.request.BookingRequest;
import com.portfolio.api.services.BookingService;
import com.portfolio.api.testdata.BookingDataFactory;
import com.portfolio.api.utils.TokenManager;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class BookingPayloadNegativeTest {

    private final BookingService bookingService =
            new BookingService();

    /*
     * TC_API_020
     * Known Defect: BUG_API_001
     * Missing mandatory field returns HTTP 500.
     */
    @Test(
            groups = {
                    "negative",
                    "regression",
                    "known-defect"
            },
            description = "TC_API_020 - Reject missing mandatory booking field [BUG_API_001]"
    )
    public void verifyMissingMandatoryField() {

        Map<String, Object> payload = createValidPayload();

        payload.remove("lastname");

        verifyRejectedPayload(
                payload,
                "TC_API_020 - Missing lastname"
        );
    }

    /*
     * TC_API_021
     * Known Defect: BUG_API_002
     * Invalid price data type is accepted.
     */
    @Test(
            groups = {
                    "negative",
                    "regression",
                    "known-defect"
            },
            description = "TC_API_021 - Reject incorrect booking field data type [BUG_API_002]"
    )
    public void verifyInvalidFieldDataType() {

        Map<String, Object> payload = createValidPayload();

        payload.put("totalprice", "invalid-price");

        verifyRejectedPayload(
                payload,
                "TC_API_021 - Invalid totalprice data type"
        );
    }

    /*
     * TC_API_022
     * Stable negative test.
     * Malformed JSON must return HTTP 400.
     */
    @Test(
            groups = {"negative", "regression"},
            description = "TC_API_022 - Reject malformed JSON request"
    )
    public void verifyMalformedJsonRequest() {

        String malformedJson = """
                {
                    "firstname": "QAUser",
                    "lastname": "Automation",
                    "totalprice":
                }
                """;

        Response response =
                bookingService.createBookingWithRawJson(
                        malformedJson
                );

        assertEquals(
                response.statusCode(),
                400,
                "Malformed JSON must be rejected"
                        + " | Response: "
                        + response.asString()
        );
    }

    /*
     * Generates a valid mutable booking payload.
     * Individual tests modify only the required field.
     */
    private Map<String, Object> createValidPayload() {

        BookingRequest booking =
                BookingDataFactory.createValidBooking();

        Map<String, Object> payload = new HashMap<>();

        payload.put("firstname", booking.firstname());
        payload.put("lastname", booking.lastname());
        payload.put("totalprice", booking.totalprice());
        payload.put("depositpaid", booking.depositpaid());

        payload.put(
                "bookingdates",
                Map.of(
                        "checkin",
                        booking.bookingdates().checkin(),
                        "checkout",
                        booking.bookingdates().checkout()
                )
        );

        payload.put(
                "additionalneeds",
                booking.additionalneeds()
        );

        return payload;
    }

    /*
     * Validates rejection of an invalid booking payload.
     * Unexpected successful creation triggers cleanup.
     */
    private void verifyRejectedPayload(
            Map<String, Object> payload,
            String scenario) {

        String token = TokenManager.generateToken();

        Response response =
                bookingService.createBookingWithCustomPayload(
                        payload
                );

        try {

            assertTrue(
                    response.statusCode() == 400
                            || response.statusCode() == 422,
                    scenario
                            + " | Expected HTTP 400 or 422"
                            + " | Actual HTTP "
                            + response.statusCode()
                            + " | Response: "
                            + response.asString()
            );

        } catch (AssertionError failure) {

            if (response.statusCode() >= 200
                    && response.statusCode() < 300) {

                try {

                    cleanupUnexpectedBooking(
                            payload,
                            response,
                            token
                    );

                } catch (RuntimeException | Error cleanupFailure) {

                    failure.addSuppressed(cleanupFailure);
                }
            }

            throw failure;
        }
    }

    /*
     * Removes unexpectedly created test bookings.
     * Ownership is verified before deletion.
     */
    private void cleanupUnexpectedBooking(
            Map<String, Object> payload,
            Response response,
            String token) {

        Integer bookingId = response.jsonPath()
                .getObject("bookingid", Integer.class);

        if (bookingId == null || bookingId <= 0) {

            throw new IllegalStateException(
                    "Unexpected successful response without "
                            + "a valid booking ID for cleanup"
            );
        }

        Response existingBooking =
                bookingService.getBookingById(bookingId);

        if (existingBooking.statusCode() == 404) {

            return;
        }

        existingBooking.then()
                .statusCode(200);

        assertEquals(
                existingBooking.jsonPath().getString("firstname"),
                payload.get("firstname"),
                "Cleanup refused: booking ownership mismatch"
        );

        bookingService.deleteBooking(bookingId, token)
                .then()
                .statusCode(201);
    }
}
