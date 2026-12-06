
package com.portfolio.api.tests.workflow;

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

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Epic("Restful Booker API")
@Feature("Booking Management")
@Owner("Rajat Patil")
public class BookingLifecycleTest {

    private final BookingService bookingService =
            new BookingService();

    @Test(
            groups = {"regression", "e2e"},
            description = "TC_API_011 - Complete booking lifecycle"
    )
    @Story("Complete Booking Lifecycle")
    @Severity(SeverityLevel.BLOCKER)
    @TmsLink("TC_API_011")
    @Description("Verify the full booking workflow from creation and retrieval through both update types and deletion.")
    public void verifyCompleteBookingLifecycle() {

        // Step 1: Create a unique booking
        try (BookingFixture fixture = BookingFixture.create()) {

            int bookingId = fixture.getBookingId();
            String token = fixture.getToken();

            BookingRequest original = fixture.getRequest();

            assertTrue(
                    bookingId > 0,
                    "Created booking must have a valid ID"
            );

            // Step 2: Retrieve and verify original booking
            assertBookingState(
                    bookingId,
                    original,
                    "Initial booking verification"
            );

            // Step 3: Perform complete booking update
            BookingRequest updated =
                    BookingDataFactory.createUpdatedBooking(original);

            BookingRequest putResponse =
                    bookingService.updateBooking(
                                    bookingId,
                                    updated,
                                    token
                            )
                            .then()
                            .statusCode(200)
                            .contentType(ContentType.JSON)
                            .extract()
                            .as(BookingRequest.class);

            assertEquals(
                    putResponse,
                    updated,
                    "PUT response must match updated booking"
            );

            assertBookingState(
                    bookingId,
                    updated,
                    "Booking state after PUT"
            );

            // Step 4: Perform partial booking update
            Map<String, Object> updates = Map.of(
                    "totalprice", 5000,
                    "additionalneeds", "Airport pickup"
            );

            BookingRequest expectedFinal =
                    new BookingRequest(
                            updated.firstname(),
                            updated.lastname(),
                            5000,
                            updated.depositpaid(),
                            updated.bookingdates(),
                            "Airport pickup"
                    );

            BookingRequest patchResponse =
                    bookingService.partiallyUpdateBooking(
                                    bookingId,
                                    updates,
                                    token
                            )
                            .then()
                            .statusCode(200)
                            .contentType(ContentType.JSON)
                            .extract()
                            .as(BookingRequest.class);

            assertEquals(
                    patchResponse,
                    expectedFinal,
                    "PATCH must update only requested fields"
            );

            // Step 5: Verify final persisted booking state
            assertBookingState(
                    bookingId,
                    expectedFinal,
                    "Final booking state after PATCH"
            );

            // Step 6: Delete the booking
            bookingService.deleteBooking(bookingId, token)
                    .then()
                    .statusCode(201);

            // Step 7: Verify the booking no longer exists
            bookingService.getBookingById(bookingId)
                    .then()
                    .statusCode(404);
        }
    }

    private void assertBookingState(
            int bookingId,
            BookingRequest expected,
            String stage) {

        BookingRequest actual =
                bookingService.getBookingById(bookingId)
                        .then()
                        .statusCode(200)
                        .contentType(ContentType.JSON)
                        .extract()
                        .as(BookingRequest.class);

        assertEquals(
                actual,
                expected,
                stage + " - persisted booking data mismatch"
        );
    }
}
