package com.portfolio.api.tests.auth;

import com.portfolio.api.config.ConfigManager;
import com.portfolio.api.services.AuthService;
import com.portfolio.api.utils.TokenManager;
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

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.assertFalse;

@Epic("Restful Booker API")
@Feature("Authentication")
@Owner("Rajat Patil")
public class AuthTest {

    private final AuthService authService = new AuthService();

    @Test(
            groups = {"smoke", "regression"},
            description = "TC_API_002 - Authenticate with valid credentials"
    )
    @Story("Valid Authentication")
    @Severity(SeverityLevel.CRITICAL)
    @TmsLink("TC_API_002")
    @Description(
            "Verify that valid credentials generate a successful " +
            "authentication response containing a non-empty token " +
            "without an authentication rejection reason."
    )
    public void verifyValidAuthentication() {

        Response response = authService.authenticate(
                ConfigManager.getUsername(),
                ConfigManager.getPassword()
        );

        response.then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("token", notNullValue())
                .body("token", not(blankOrNullString()))
                .body("reason", nullValue());

        String token = TokenManager.requireToken(response);

        assertFalse(token.isBlank(),
                "Authentication token must not be blank");
    }

    @Test(
            groups = {"regression", "negative"},
            description = "TC_API_003 - Reject invalid credentials"
    )
    @Story("Invalid Authentication")
    @Severity(SeverityLevel.CRITICAL)
    @TmsLink("TC_API_003")
    @Description(
            "Verify that authentication using an invalid password " +
            "is rejected with the expected Bad credentials response " +
            "and does not generate an authentication token."
    )
    public void verifyInvalidAuthentication() {

        authService.authenticate(
                        ConfigManager.getUsername(),
                        "invalid-demo-password"
                )
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("reason", equalTo("Bad credentials"))
                .body("token", nullValue());
    }
}
