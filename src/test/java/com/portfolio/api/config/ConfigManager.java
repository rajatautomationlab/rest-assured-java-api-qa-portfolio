package com.portfolio.api.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Properties;

public final class ConfigManager {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = ConfigManager.class
                .getClassLoader()
                .getResourceAsStream("config/config.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                        "config.properties file not found");
            }

            PROPERTIES.load(input);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to load configuration", e);
        }
    }

    private ConfigManager() {
    }

    public static String get(String key) {

        String value = System.getProperty(key);

        if (value == null || value.isBlank()) {
            String envKey = key.toUpperCase(Locale.ROOT)
                    .replace('.', '_');

            value = System.getenv(envKey);
        }

        if (value == null || value.isBlank()) {
            value = PROPERTIES.getProperty(key);
        }

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Missing configuration property: " + key);
        }

        return value;
    }

    public static String getBaseUrl() {
        return get("api.base.url");
    }

    public static String getUsername() {
        return get("api.username");
    }

    public static String getPassword() {
        return get("api.password");
    }
}