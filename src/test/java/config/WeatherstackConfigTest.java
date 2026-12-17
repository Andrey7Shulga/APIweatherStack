package config;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class WeatherstackConfigTest {

    @Test
    public void shouldLoadBaseUri() {
        WeatherstackConfig config = new WeatherstackConfig();

        assertEquals(
                "https://api.apilayer.net/weatherstack/",
                config.getBaseUri()
        );
    }

    @Test
    public void shouldLoadAcceptHeader() {
        WeatherstackConfig config = new WeatherstackConfig();

        assertEquals(
                "application/json",
                config.getAcceptHeader()
        );
    }
}
