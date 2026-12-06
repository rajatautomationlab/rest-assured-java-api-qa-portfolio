
package com.portfolio.api.tests.booking;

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
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

@Epic("Restful Booker API")
@Feature("Booking Management")
@Owner("Rajat Patil")
public class BookingTest {

    private final BookingService bookingService =
            new BookingService();

    @Test(
            groups = {"smoke", "regression"},
            description = "TC_API_004 - Retrieve booking IDs"
    )
    @Story("List Booking IDs")
    @Severity(SeverityLevel.NORMAL)
    @TmsLink("TC_API_004")
    @Description("Verify that the booking list returns a JSON array with positive booking IDs.")
    public void verifyGetAllBookings() {

        bookingService.getAllBookings()
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("$", instanceOf(List.class))
                .body("bookingid", everyItem(
                        allOf(
                                notNullValue(),
                                greaterThan(0)
                        )
                ));
    }

    @Test(
            groups = {"regression"},
            description = "TC_API_005 - Create a new booking"
    )
    @Story("Create Booking")
    @Severity(SeverityLevel.CRITICAL)
    @TmsLink("TC_API_005")
    @Description("Verify that a new booking receives a valid ID and its details are persisted.")
    public void verifyCreateBooking() {

        try (BookingFixture fixture = BookingFixture.create()) {

            assertTrue(
                    fixture.getBookingId() > 0,
                    "Booking must have a valid ID"
            );

            assertPersistedBooking(
                    fixture.getBookingId(),
                    fixture.getRequest()
            );
        }
    }

    @Test(
            groups = {"regression"},
            description = "TC_API_006 - Retrieve booking by ID"
    )
    @Story("Retrieve Booking")
    @Severity(SeverityLevel.CRITICAL)
    @TmsLink("TC_API_006")
    @Description("Verify that retrieving a booking by ID returns its persisted details.")
    public void verifyGetBookingById() {

        try (BookingFixture fixture = BookingFixture.create()) {

            assertPersistedBooking(
                    fixture.getBookingId(),
                    fixture.getRequest()
            );
        }
    }

    @Test(
            groups = {"regression"},
            description = "TC_API_007 - Update complete booking"
    )
    @Story("Update Booking")
    @Severity(SeverityLevel.CRITICAL)
    @TmsLink("TC_API_007")
    @Description("Verify that a complete update returns and persists the replacement booking details.")
    public void verifyUpdateBooking() {

        try (BookingFixture fixture = BookingFixture.create()) {

            BookingRequest updatedRequest =
                    BookingDataFactory.createUpdatedBooking(
                            fixture.getRequest()
                    );

            BookingRequest actualBooking =
                    bookingService.updateBooking(
                                    fixture.getBookingId(),
                                    updatedRequest,
                                    fixture.getToken()
                            )
                            .then()
                            .statusCode(200)
                            .contentType(ContentType.JSON)
                            .extract()
                            .as(BookingRequest.class);

            assertEquals(
                    actualBooking,
                    updatedRequest,
                    "PUT response must match updated booking"
            );

            assertPersistedBooking(
                    fixture.getBookingId(),
                    updatedRequest
            );
        }
    }

    @Test(
            groups = {"regression"},
            description = "TC_API_008 - Partially update booking"
    )
    @Story("Partially Update Booking")
    @Severity(SeverityLevel.CRITICAL)
    @TmsLink("TC_API_008")
    @Description("Verify that a partial update changes the requested fields and preserves the other booking details.")
    public void verifyPartialUpdateBooking() {

        try (BookingFixture fixture = BookingFixture.create()) {

            BookingRequest original = fixture.getRequest();

            Map<String, Object> updates = Map.of(
                    "totalprice", 4500,
                    "additionalneeds", "Lunch"
            );

            BookingRequest expectedBooking =
                    new BookingRequest(
                            original.firstname(),
                            original.lastname(),
                            4500,
                            original.depositpaid(),
                            original.bookingdates(),
                            "Lunch"
                    );

            BookingRequest actualBooking =
                    bookingService.partiallyUpdateBooking(
                                    fixture.getBookingId(),
                                    updates,
                                    fixture.getToken()
                            )
                            .then()
                            .statusCode(200)
                            .contentType(ContentType.JSON)
                            .extract()
                            .as(BookingRequest.class);

            assertEquals(
                    actualBooking,
                    expectedBooking,
                    "PATCH must update only requested fields"
            );

            assertPersistedBooking(
                    fixture.getBookingId(),
                    expectedBooking
            );
        }
    }

    @Test(
            groups = {"regression"},
            description = "TC_API_009 - Delete booking"
    )
    @Story("Delete Booking")
    @Severity(SeverityLevel.CRITICAL)
    @TmsLink("TC_API_009")
    @Description("Verify that deleting a booking succeeds and later retrieval returns HTTP 404.")
    public void verifyDeleteBooking() {

        try (BookingFixture fixture = BookingFixture.create()) {

            bookingService.deleteBooking(
                            fixture.getBookingId(),
                            fixture.getToken()
                    )
                    .then()
                    .statusCode(201);

            bookingService.getBookingById(
                            fixture.getBookingId()
                    )
                    .then()
                    .statusCode(404);
        }
    }

    @Test(
            groups = {"regression"},
            description = "TC_API_010 - Filter bookings by customer name"
    )
    @Story("Filter Bookings")
    @Severity(SeverityLevel.NORMAL)
    @TmsLink("TC_API_010")
    @Description("Verify that filtering by customer name includes the matching booking ID.")
    public void verifyFilterBookingsByName() {

        try (BookingFixture fixture = BookingFixture.create()) {

            BookingRequest request = fixture.getRequest();

            bookingService.filterBookings(
                            request.firstname(),
                            request.lastname()
                    )
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body(
                            "bookingid",
                            hasItem(fixture.getBookingId())
                    );
        }
    }

    private void assertPersistedBooking(
            int bookingId,
            BookingRequest expectedBooking) {

        Response response =
                bookingService.getBookingById(bookingId);

        assertEquals(
                response.statusCode(),
                200,
                "Failed to retrieve booking ID: " + bookingId
                        + " | Customer: "
                        + expectedBooking.firstname()
                        + " | Response: "
                        + response.asString()
        );

        BookingRequest actualBooking =
                response.then()
                        .contentType(ContentType.JSON)
                        .extract()
                        .as(BookingRequest.class);

        assertEquals(
                actualBooking,
                expectedBooking,
                "Persisted booking must match expected data"
        );
    }
}
