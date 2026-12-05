
package com.portfolio.api.tests.negative;

import com.portfolio.api.services.BookingService;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.equalTo;

public class BookingNegativeTest {

    private final BookingService bookingService =
            new BookingService();

    @Test(
            groups = {"negative", "regression"},
            description = "TC_API_016 - Retrieve nonexistent booking"
    )
    public void verifyGetNonexistentBooking() {

        int nonexistentBookingId = Integer.MAX_VALUE;

        bookingService.getBookingById(nonexistentBookingId)
                .then()
                .statusCode(404)
                .body(equalTo("Not Found"));
    }
}
