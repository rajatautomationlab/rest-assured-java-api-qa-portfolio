
package com.portfolio.api.tests.booking;

import com.portfolio.api.models.request.BookingRequest;
import com.portfolio.api.services.BookingService;
import com.portfolio.api.testdata.BookingDataFactory;
import com.portfolio.api.testdata.BookingFixture;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

public class BookingTest {

    private final BookingService bookingService =
            new BookingService();

    @Test(
            groups = {"smoke", "regression"},
            description = "TC_API_004 - Retrieve booking IDs"
    )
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
