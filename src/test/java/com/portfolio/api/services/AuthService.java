package com.portfolio.api.services;

import com.portfolio.api.constants.ApiEndpoints;
import com.portfolio.api.specs.RequestSpecFactory;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class AuthService {

    public Response authenticate(String username, String password) {

        Map<String, String> payload = Map.of(
                "username", username,
                "password", password
        );

        return given()
                .spec(RequestSpecFactory.jsonSpec())
                .body(payload)
                .when()
                .post(ApiEndpoints.AUTH);
    }
}