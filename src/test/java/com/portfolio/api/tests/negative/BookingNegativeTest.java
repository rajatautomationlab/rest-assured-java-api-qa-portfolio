
package com.portfolio.api.tests.negative;

import com.portfolio.api.services.BookingService;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.equalTo;

@Epic("Restful Booker API")
@Feature("Booking Management")
@Owner("Rajat Patil")
public class BookingNegativeTest {

    private final BookingService bookingService =
            new BookingService();

    @Test(
            groups = {"negative", "regression"},
            description = "TC_API_016 - Retrieve nonexistent booking"
    )
    @Story("Retrieve Missing Booking")
    @Severity(SeverityLevel.NORMAL)
    @TmsLink("TC_API_016")
    @Description("Verify that retrieving a nonexistent booking returns HTTP 404.")
    public void verifyGetNonexistentBooking() {

        int nonexistentBookingId = Integer.MAX_VALUE;

        bookingService.getBookingById(nonexistentBookingId)
                .then()
                .statusCode(404)
                .body(equalTo("Not Found"));
    }
}
