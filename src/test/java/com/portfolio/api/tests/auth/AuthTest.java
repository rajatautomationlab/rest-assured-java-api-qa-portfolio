package com.portfolio.api.tests.auth;

import com.portfolio.api.config.ConfigManager;
import com.portfolio.api.services.AuthService;
import com.portfolio.api.utils.TokenManager;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.assertFalse;

public class AuthTest {

    private final AuthService authService = new AuthService();

    @Test(
            groups = {"smoke", "regression"},
            description = "TC_API_002 - Authenticate with valid credentials"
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