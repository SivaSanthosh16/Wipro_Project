package com.fahimalam.qa.api;

import com.fahimalam.qa.config.Config;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;

public final class ApiConfig {

    private ApiConfig() {
    }

    public static RequestSpecification requestSpecification() {
        String provider = Config.get("api.provider", "jsonplaceholder").toLowerCase();
        String defaultBaseUrl = switch (provider) {
            case "reqres" -> "https://reqres.in/api";
            case "jsonplaceholder" -> "https://jsonplaceholder.typicode.com";
            default -> throw new IllegalArgumentException("Unsupported API provider: " + provider);
        };
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(Config.get("api.base.url", defaultBaseUrl))
                .addHeader("Accept", "application/json");
        String apiKey = Config.get("api.key");
        if (!apiKey.isBlank()) {
            builder.addHeader("x-api-key", apiKey);
        }
        return builder.build();
    }
}