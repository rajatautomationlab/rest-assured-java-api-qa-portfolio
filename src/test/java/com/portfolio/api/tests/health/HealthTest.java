package com.portfolio.api.tests.health;

import com.portfolio.api.services.HealthService;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.equalTo;

@Epic("Restful Booker API")
@Feature("Health and Availability")
@Owner("Rajat Patil")
public class HealthTest {

    private final HealthService healthService = new HealthService();

    @Test(
            groups = {"smoke", "regression"},
            description = "TC_API_001 - Verify API health check"
    )
    @Story("API Health Check")
    @Severity(SeverityLevel.BLOCKER)
    @TmsLink("TC_API_001")
    @Description(
            "Verify that the Restful Booker API is available " +
            "and returns HTTP 201 with the expected Created response."
    )
    public void verifyApiHealthCheck() {

        healthService.ping()
                .then()
                .statusCode(201)
                .body(equalTo("Created"));
    }
}
