
package com.portfolio.api.tests.contract;

import com.portfolio.api.config.ConfigManager;
import com.portfolio.api.services.AuthService;
import com.portfolio.api.services.BookingService;
import com.portfolio.api.testdata.BookingFixture;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import static io.restassured.module.jsv.JsonSchemaValidator
        .matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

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
