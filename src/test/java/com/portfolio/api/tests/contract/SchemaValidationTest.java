
package com.portfolio.api.tests.contract;

import com.portfolio.api.config.ConfigManager;
import com.portfolio.api.services.AuthService;
import com.portfolio.api.services.BookingService;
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

import static io.restassured.module.jsv.JsonSchemaValidator
        .matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

@Epic("Restful Booker API")
@Feature("API Contracts")
@Owner("Rajat Patil")
public class SchemaValidationTest {

    private final AuthService authService =
            new AuthService();

    private final BookingService bookingService =
            new BookingService();

    private static final String SCHEMA_PATH = "schemas/";

    @Test(
            groups = {"contract", "regression"},
            description = "TC_API_012 - Validate authentication response schema"
    )
    @Story("Authentication Response Schema")
    @Severity(SeverityLevel.CRITICAL)
    @TmsLink("TC_API_012")
    @Description("Verify that successful authentication matches the JSON schema and returns a token without a rejection reason.")
    public void verifyAuthenticationResponseSchema() {

        authService.authenticate(
                        ConfigManager.getUsername(),
                        ConfigManager.getPassword()
                )
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body(matchesJsonSchemaInClasspath(
                        SCHEMA_PATH + "auth-response-schema.json"
                ))
                .body("token", not(blankOrNullString()))
                .body("reason", nullValue());
    }

    @Test(
            groups = {"contract", "regression"},
            description = "TC_API_013 - Validate booking creation response schema"
    )
    @Story("Booking Creation Response Schema")
    @Severity(SeverityLevel.CRITICAL)
    @TmsLink("TC_API_013")
    @Description("Verify that the booking creation response matches its JSON schema.")
    public void verifyCreateBookingResponseSchema() {

        try (BookingFixture fixture = BookingFixture.create()) {

            fixture.getCreationResponse()
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body(matchesJsonSchemaInClasspath(
                            SCHEMA_PATH
                                    + "create-booking-response-schema.json"
                    ));
        }
    }

    @Test(
            groups = {"contract", "regression"},
            description = "TC_API_014 - Validate booking retrieval response schema"
    )
    @Story("Booking Retrieval Response Schema")
    @Severity(SeverityLevel.CRITICAL)
    @TmsLink("TC_API_014")
    @Description("Verify that the response for a booking retrieved by ID matches its JSON schema.")
    public void verifyGetBookingResponseSchema() {

        try (BookingFixture fixture = BookingFixture.create()) {

            bookingService.getBookingById(
                            fixture.getBookingId()
                    )
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body(matchesJsonSchemaInClasspath(
                            SCHEMA_PATH + "booking-response-schema.json"
                    ));
        }
    }

    @Test(
            groups = {"contract", "regression"},
            description = "TC_API_015 - Validate booking IDs response schema"
    )
    @Story("Booking IDs Response Schema")
    @Severity(SeverityLevel.NORMAL)
    @TmsLink("TC_API_015")
    @Description("Verify that the booking list matches its JSON schema and contains the ID of the created booking.")
    public void verifyBookingIdsResponseSchema() {

        try (BookingFixture fixture = BookingFixture.create()) {

            bookingService.getAllBookings()
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body(matchesJsonSchemaInClasspath(
                            SCHEMA_PATH
                                    + "booking-ids-response-schema.json"
                    ))
                    .body(
                            "bookingid",
                            hasItem(fixture.getBookingId())
                    );
        }
    }
}
