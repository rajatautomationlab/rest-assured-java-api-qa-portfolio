package com.portfolio.api.testdata;

import com.portfolio.api.models.request.BookingRequest;
import com.portfolio.api.models.response.BookingResponse;
import com.portfolio.api.services.BookingService;
import com.portfolio.api.utils.TokenManager;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.testng.Assert.*;

public final class  BookingFixture implements AutoCloseable {

    private static final Logger LOGGER = LoggerFactory.getLogger(BookingFixture.class);

    private final BookingService bookingService;
    private final BookingRequest request;
    private final String token;

    private Integer bookingId;
    private Response creationResponse;

    private BookingFixture(BookingRequest request) {

        this.bookingService = new BookingService();
        this.request = request;
        this.token = TokenManager.generateToken();
    }

    public static BookingFixture create() {

        return create(
                BookingDataFactory.createValidBooking()
        );
    }

    public static BookingFixture create(
            BookingRequest request) {

        BookingFixture fixture =
                new BookingFixture(request);

        try {

            fixture.createBooking();

            return fixture;

        } catch (RuntimeException | Error failure) {

            try {

                fixture.close();

            } catch (RuntimeException | Error cleanupFailure) {

                failure.addSuppressed(cleanupFailure);
            }

            throw failure;
        }
    }

    private void createBooking() {

        creationResponse = bookingService.createBooking(request);

        creationResponse.then()
                .statusCode(200)
                .contentType(ContentType.JSON);

        bookingId = creationResponse.jsonPath()
                .getObject("bookingid", Integer.class);

        assertNotNull(
                bookingId,
                "Booking ID must not be null"
        );

        assertTrue(
                bookingId > 0,
                "Booking ID must be positive"
        );

        BookingResponse createdBooking =
                creationResponse.as(BookingResponse.class);

        assertEquals(
                createdBooking.booking(),
                request,
                "Created booking must match request"
        );
    }

    public int getBookingId() {
        return bookingId;
    }

    public BookingRequest getRequest() {
        return request;
    }

    public String getToken() {
        return token;
    }

    public Response getCreationResponse() {
        return creationResponse;
    }

    @Override
    public void close() {
        try {
            deleteOwnedBooking();
        } catch (RuntimeException | Error failure) {
            LOGGER.warn("event=booking_cleanup_failed exception_type={}", failure.getClass().getSimpleName());
            throw failure;
        }
    }

    private void deleteOwnedBooking() {
        if (bookingId == null || bookingId <= 0) {
            return;
        }

        Response existingBooking =
                bookingService.getBookingById(bookingId);

        if (existingBooking.statusCode() == 404) {
            bookingId = null;
            return;
        }

        existingBooking.then().statusCode(200);

        String actualFirstname =
                existingBooking.jsonPath().getString("firstname");

        assertEquals(
                actualFirstname,
                request.firstname(),
                "Cleanup refused: booking ownership mismatch"
        );

        bookingService.deleteBooking(bookingId, token)
                .then()
                .statusCode(201);

        bookingId = null;
    }
}
