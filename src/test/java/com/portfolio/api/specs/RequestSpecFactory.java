package com.portfolio.api.specs;

import com.portfolio.api.config.ConfigManager;
import com.portfolio.api.reporting.AllureHttpFilter;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;

public final class RequestSpecFactory {

    private RequestSpecFactory() {
    }

    public static RequestSpecification baseSpec() {

        return new RequestSpecBuilder()
                .setBaseUri(ConfigManager.getBaseUrl())
                .addFilter(new AllureHttpFilter())
                .build();
    }

    public static RequestSpecification jsonSpec() {

        return new RequestSpecBuilder()
                .addRequestSpecification(baseSpec())
                .setContentType("application/json")
                .setAccept("application/json")
                .build();
    }
}
