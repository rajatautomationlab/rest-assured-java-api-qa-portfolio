
package com.portfolio.api.tests.negative;

import com.portfolio.api.models.request.BookingRequest;
import com.portfolio.api.services.BookingService;
import com.portfolio.api.testdata.BookingDataFactory;
import com.portfolio.api.testdata.BookingFixture;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.equalTo;
import static org.testng.Assert.assertEquals;

@Epic("Restful Booker API")
@Feature("Booking Authorization")
@Owner("Rajat Patil")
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
    @Story("Reject Unauthenticated Update")
    @Severity(SeverityLevel.CRITICAL)
    @TmsLink("TC_API_017")
    @Description("Verify that an unauthenticated PUT returns HTTP 403 and preserves the existing booking.")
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
    @Story("Reject Update with Invalid Token")
    @Severity(SeverityLevel.CRITICAL)
    @TmsLink("TC_API_018")
    @Description("Verify that a PATCH with an invalid token returns HTTP 403 and preserves the existing booking.")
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
    @Story("Reject Unauthenticated Deletion")
    @Severity(SeverityLevel.CRITICAL)
    @TmsLink("TC_API_019")
    @Description("Verify that an unauthenticated DELETE returns HTTP 403 and the booking can still be retrieved.")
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
