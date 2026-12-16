package config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class WeatherstackConfig {

    private final String baseUri;
    private final String acceptHeader;

    public WeatherstackConfig() {
        Properties properties = new Properties();

        try (InputStream input = getClass()
                .getResourceAsStream("/configuration.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                        "configuration.properties not found in classpath."
                );
            }

            properties.load(input);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to load application configuration.", e
            );
        }

        this.baseUri = requireProperty(properties, "base_uri");
        this.acceptHeader = requireProperty(properties, "app_header_json");
    }

    public String getBaseUri() {
        return baseUri;
    }

    public String getAcceptHeader() {
        return acceptHeader;
    }

    public String getApiKey() {
        return requireEnvironmentVariable("WEATHERSTACK_API_KEY");
    }

    private String requireProperty(Properties properties, String name) {
        String value = properties.getProperty(name);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Required configuration property is missing: " + name
            );
        }

        return value.trim();
    }

    private String requireEnvironmentVariable(String name) {
        String value = System.getenv(name);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Required environment variable is not set: " + name
            );
        }

        return value;
    }
}
