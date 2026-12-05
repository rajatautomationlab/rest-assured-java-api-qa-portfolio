
package com.portfolio.api.tests.auth;

import com.portfolio.api.config.ConfigManager;
import com.portfolio.api.services.AuthService;
import io.restassured.http.ContentType;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.nullValue;

public class AuthDataDrivenTest {

    private final AuthService authService =
            new AuthService();

    @DataProvider(
            name = "invalidCredentials",
            parallel = false
    )
    public Object[][] invalidCredentials() {

        return new Object[][]{
                {"Invalid username"},
                {"Empty username"},
                {"Empty password"}
        };
    }

    @Test(
            groups = {
                    "negative",
                    "data-driven",
                    "regression"
            },
            dataProvider = "invalidCredentials",
            description = "TC_API_025 - Reject invalid authentication combinations"
    )
    public void verifyInvalidCredentials(String scenario) {

        String username = ConfigManager.getUsername();
        String password = ConfigManager.getPassword();

        switch (scenario) {

            case "Invalid username" ->
                    username = "invalid-demo-user";

            case "Empty username" ->
                    username = "";

            case "Empty password" ->
                    password = "";

            default ->
                    throw new IllegalArgumentException(
                            "Unsupported scenario: " + scenario
                    );
        }

        authService.authenticate(username, password)
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("reason", equalTo("Bad credentials"))
                .body("token", nullValue());
    }
}
