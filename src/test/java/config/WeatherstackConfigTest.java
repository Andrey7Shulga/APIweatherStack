package config;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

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
