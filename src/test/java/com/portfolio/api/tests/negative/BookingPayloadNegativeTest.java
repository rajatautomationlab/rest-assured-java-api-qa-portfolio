
package com.portfolio.api.tests.negative;

import com.portfolio.api.models.request.BookingRequest;
import com.portfolio.api.services.BookingService;
import com.portfolio.api.testdata.BookingDataFactory;
import com.portfolio.api.utils.TokenManager;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;
import org.testng.annotations.DataProvider;
import java.time.LocalDate;

import java.util.HashMap;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Epic("Restful Booker API")
@Feature("Booking Validation")
@Owner("Rajat Patil")
public class BookingPayloadNegativeTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(BookingPayloadNegativeTest.class);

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
    @Story("Required Booking Fields")
    @Severity(SeverityLevel.NORMAL)
    @TmsLink("TC_API_020")
    @Issue("BUG_API_001")
    @Description("Verify that a booking request missing a mandatory field is rejected with a client error.")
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
    @Story("Booking Field Types")
    @Severity(SeverityLevel.CRITICAL)
    @TmsLink("TC_API_021")
    @Issue("BUG_API_002")
    @Description("Verify that a booking request with an invalid price type is rejected with a client error.")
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
    @Story("Malformed Booking JSON")
    @Severity(SeverityLevel.NORMAL)
    @TmsLink("TC_API_022")
    @Description("Verify that a booking request containing malformed JSON is rejected.")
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
        );
    }

    @DataProvider(
            name = "invalidBookingDateData",
            parallel = false
    )
    public Object[][] invalidBookingDateData() {

        return new Object[][]{
                {"Checkout before checkin", -1},
                {"Checkout equal to checkin", 0}
        };
    }

    @Test(
            groups = {
                    "negative",
                    "boundary",
                    "data-driven",
                    "regression",
                    "known-defect"
            },
            dataProvider = "invalidBookingDateData",
            description = "TC_API_024 - Reject invalid booking date combinations [BUG_API_003]"
    )
    @Story("Booking Date Validation")
    @Severity(SeverityLevel.NORMAL)
    @TmsLink("TC_API_024")
    @Issue("BUG_API_003")
    @Description("Verify that invalid check-in and checkout combinations are rejected with a client error.")
    public void verifyInvalidBookingDates(
            String scenario,
            int checkoutOffset) {

        Map<String, Object> payload = createValidPayload();

        LocalDate checkin = LocalDate.now().plusDays(7);

        LocalDate checkout = checkin.plusDays(checkoutOffset);

        payload.put(
                "bookingdates",
                Map.of(
                        "checkin", checkin.toString(),
                        "checkout", checkout.toString()
                )
        );

        verifyRejectedPayload(
                payload,
                "TC_API_024 - " + scenario
                        + " | Checkin: " + checkin
                        + " | Checkout: " + checkout
        );
    }


    @Test(
            groups = {
                    "negative",
                    "regression",
                    "known-defect"
            },
            description = "TC_API_026 - Reject unsupported content type [BUG_API_004]"
    )
    @Story("Booking Request Content Type")
    @Severity(SeverityLevel.NORMAL)
    @TmsLink("TC_API_026")
    @Issue("BUG_API_004")
    @Description("Verify that an unsupported booking request content type returns HTTP 415.")
    public void verifyUnsupportedContentType() {

        Map<String, Object> payload = createValidPayload();

        String rawPayload = """
            {
                "firstname": "%s",
                "lastname": "Automation",
                "totalprice": 2500,
                "depositpaid": true,
                "bookingdates": {
                    "checkin": "%s",
                    "checkout": "%s"
                },
                "additionalneeds": "Breakfast"
            }
            """.formatted(
                payload.get("firstname"),
                LocalDate.now().plusDays(7),
                LocalDate.now().plusDays(12)
        );

        String token = TokenManager.generateToken();

        Response response =
                bookingService.createBookingWithContentType(
                        rawPayload,
                        "text/plain"
                );

        try {

            assertEquals(
                    response.statusCode(),
                    415,
                    "TC_API_026 - Unsupported content type"
                            + " | Expected HTTP 415"
                            + " | Actual HTTP "
                            + response.statusCode()
                            + " | Response: [omitted]"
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

                    LOGGER.warn("event=unexpected_booking_cleanup_failed exception_type={}",
                            cleanupFailure.getClass().getSimpleName());
                    failure.addSuppressed(cleanupFailure);
                }
            }

            throw failure;
        }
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
                            + " | Response: [omitted]"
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

                    LOGGER.warn("event=unexpected_booking_cleanup_failed exception_type={}",
                            cleanupFailure.getClass().getSimpleName());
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
