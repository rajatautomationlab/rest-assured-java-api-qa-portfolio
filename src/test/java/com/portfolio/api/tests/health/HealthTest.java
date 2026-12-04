package com.portfolio.api.tests.health;

import com.portfolio.api.services.HealthService;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.equalTo;

public class HealthTest {

    private final HealthService healthService = new HealthService();

    @Test(
            groups = {"smoke", "regression"},
            description = "TC_API_001 - Verify API health check"
    )
    public void verifyApiHealthCheck() {

        healthService.ping()
                .then()
                .statusCode(201)
                .body(equalTo("Created"));
    }
}