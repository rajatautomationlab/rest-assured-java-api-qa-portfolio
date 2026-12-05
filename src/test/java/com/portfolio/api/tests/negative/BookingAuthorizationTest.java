
package com.portfolio.api.tests.negative;

import com.portfolio.api.models.request.BookingRequest;
import com.portfolio.api.services.BookingService;
import com.portfolio.api.testdata.BookingDataFactory;
import com.portfolio.api.testdata.BookingFixture;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.equalTo;
import static org.testng.Assert.assertEquals;

public class BookingAuthorizationTest {

    private final BookingService bookingService =
            new BookingService();

    @Test(
            groups = {
                    "negative",
                    "authorization",
                    "regression"
            },
            description = "TC_API_017 - Reject PUT without authentication"
    )
    public void verifyUpdateWithoutAuthentication() {

        try (BookingFixture fixture = BookingFixture.create()) {

            BookingRequest updatedRequest =
                    BookingDataFactory.createUpdatedBooking(
                            fixture.getRequest()
                    );

            bookingService.updateBooking(
                            fixture.getBookingId(),
                            updatedRequest,
                            null
                    )
                    .then()
                    .statusCode(403)
                    .body(equalTo("Forbidden"));

            assertBookingUnchanged(fixture);
        }
    }

    @Test(
            groups = {
                    "negative",
                    "authorization",
                    "regression"
            },
            description = "TC_API_018 - Reject PATCH with invalid token"
    )
    public void verifyPartialUpdateWithInvalidToken() {

        try (BookingFixture fixture = BookingFixture.create()) {

            String invalidToken =
                    "invalid-" + UUID.randomUUID();

            Map<String, Object> updates = Map.of(
                    "totalprice", 9999,
                    "additionalneeds", "Unauthorized modification"
            );

            bookingService.partiallyUpdateBooking(
                            fixture.getBookingId(),
                            updates,
                            invalidToken
                    )
                    .then()
                    .statusCode(403)
                    .body(equalTo("Forbidden"));

            assertBookingUnchanged(fixture);
        }
    }

    @Test(
            groups = {
                    "negative",
                    "authorization",
                    "regression"
            },
            description = "TC_API_019 - Reject DELETE without authentication"
    )
    public void verifyDeleteWithoutAuthentication() {

        try (BookingFixture fixture = BookingFixture.create()) {

            bookingService.deleteBooking(
                            fixture.getBookingId(),
                            null
                    )
                    .then()
                    .statusCode(403)
                    .body(equalTo("Forbidden"));

            assertBookingUnchanged(fixture);
        }
    }

    private void assertBookingUnchanged(
            BookingFixture fixture) {

        BookingRequest actualBooking =
                bookingService.getBookingById(
                                fixture.getBookingId()
                        )
                        .then()
                        .statusCode(200)
                        .contentType(ContentType.JSON)
                        .extract()
                        .as(BookingRequest.class);

        assertEquals(
                actualBooking,
                fixture.getRequest(),
                "Unauthorized operation must not modify "
                        + "or delete booking ID: "
                        + fixture.getBookingId()
        );
    }
}
