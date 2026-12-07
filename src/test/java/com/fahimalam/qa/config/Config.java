package com.fahimalam.qa.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class Config {

    private static final Properties PROPERTIES = loadProperties();

    private Config() {
    }

    public static String get(String key) {
        return get(key, "");
    }

    public static String get(String key, String defaultValue) {
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.isBlank()) {
            return systemValue.trim();
        }

        String environmentValue = System.getenv(environmentName(key));
        if (environmentValue == null && "api.key".equals(key)) {
            environmentValue = System.getenv("REQRES_API_KEY");
        }
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue.trim();
        }

        String configuredValue = PROPERTIES.getProperty(key);
        return configuredValue == null || configuredValue.isBlank()
                ? defaultValue
                : configuredValue.trim();
    }

    public static int getInt(String key, int defaultValue) {
        String value = get(key, Integer.toString(defaultValue));
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Configuration '" + key + "' must be an integer", exception);
        }
    }

    private static String environmentName(String key) {
        return key.replace('.', '_').replace('-', '_').toUpperCase();
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream stream = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (stream != null) {
                properties.load(stream);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load config.properties", exception);
        }
        return properties;
    }
}