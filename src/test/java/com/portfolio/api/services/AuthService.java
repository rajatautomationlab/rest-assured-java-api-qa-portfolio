package com.portfolio.api.services;

import com.portfolio.api.constants.ApiEndpoints;
import com.portfolio.api.models.request.AuthRequest;
import com.portfolio.api.specs.RequestSpecFactory;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class AuthService {

    public Response authenticate(String username, String password) {

        AuthRequest payload = new AuthRequest(username, password);

        return given()
                .spec(RequestSpecFactory.jsonSpec())
                .body(payload)
                .when()
                .post(ApiEndpoints.AUTH);
    }
}