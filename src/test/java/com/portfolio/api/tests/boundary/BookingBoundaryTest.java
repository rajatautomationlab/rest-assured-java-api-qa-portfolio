
package com.portfolio.api.tests.boundary;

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
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

@Epic("Restful Booker API")
@Feature("Booking Validation")
@Owner("Rajat Patil")
public class BookingBoundaryTest {

    private final BookingService bookingService =
            new BookingService();

    @DataProvider(
            name = "bookingPriceData",
            parallel = false
    )
    public Object[][] bookingPriceData() {

        return new Object[][]{
                {"Minimum positive price", 1},
                {"Adjacent positive price", 2},
                {"Typical booking price", 2500},
                {"Large booking price", 1000000}
        };
    }

    @Test(
            groups = {
                    "boundary",
                    "data-driven",
                    "regression"
            },
            dataProvider = "bookingPriceData",
            description = "TC_API_023 - Validate booking price boundary values"
    )
    @Story("Booking Price Boundaries")
    @Severity(SeverityLevel.NORMAL)
    @TmsLink("TC_API_023")
    @Description("Verify that representative positive prices are returned when a booking is created and later retrieved.")
    public void verifyBookingPrice(
            String scenario,
            int price) {

        BookingRequest original =
                BookingDataFactory.createValidBooking();

        BookingRequest customRequest =
                new BookingRequest(
                        original.firstname(),
                        original.lastname(),
                        price,
                        original.depositpaid(),
                        original.bookingdates(),
                        original.additionalneeds()
                );

        try (BookingFixture fixture =
                     BookingFixture.create(customRequest)) {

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
                    actualBooking.totalprice(),
                    price,
                    scenario
                            + " | Booking price mismatch"
                            + " | Booking ID: "
                            + fixture.getBookingId()
            );

            assertEquals(
                    actualBooking,
                    customRequest,
                    scenario
                            + " | Persisted booking data mismatch"
            );
        }
    }
}
