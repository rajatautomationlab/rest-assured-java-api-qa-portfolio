package com.portfolio.api.services;

import com.portfolio.api.constants.ApiEndpoints;
import com.portfolio.api.specs.RequestSpecFactory;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class HealthService {

    public Response ping() {

        return given()
                .spec(RequestSpecFactory.baseSpec())
                .when()
                .get(ApiEndpoints.PING);
    }
}