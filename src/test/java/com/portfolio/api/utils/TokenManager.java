package com.portfolio.api.utils;

import com.portfolio.api.config.ConfigManager;
import com.portfolio.api.models.response.AuthResponse;
import com.portfolio.api.services.AuthService;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

public final class TokenManager {

    private TokenManager() {
    }

    public static String generateToken() {

        Response response = new AuthService().authenticate(
                ConfigManager.getUsername(),
                ConfigManager.getPassword()
        );

        return requireToken(response);
    }

    public static String requireToken(Response response) {

        AuthResponse authResponse = response.then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract()
                .as(AuthResponse.class);

        String token = authResponse.token();

        if (token == null || token.isBlank()) {
            throw new IllegalStateException(
                    "Authentication failed: No valid token received"
            );
        }

        return token;
    }
}