package weatherService;

import config.WeatherstackConfig;
import dto.response.CurrentWeatherResponse;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import io.restassured.filter.Filter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import filters.SafeLoggingPrintStream;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class ApiCore {

    private static final Logger log =
            LoggerFactory.getLogger(ApiCore.class);

    private final WeatherstackConfig config;

    private final Filter[] additionalFilters;

    public ApiCore() {
        this(new Filter[0]);
    }

    public ApiCore(Filter... additionalFilters) {
        this.config = new WeatherstackConfig();
        this.additionalFilters = additionalFilters;
    }

    public Response getWeatherForACityWithKey(
            String city, String endpoint, String key) {

        RestAssured.config = RestAssured.config()
                .logConfig(RestAssured.config().getLogConfig()
                        .defaultStream(SafeLoggingPrintStream.getInstance())
                        .enableLoggingOfRequestAndResponseIfValidationFails());

        RequestSpecification requestSpecification =
                RequestSpec.baseRequestSpecJson(config, additionalFilters);

        Map<String, String> query = new HashMap<>();
        query.put("access_key", key);
        query.put("query", city);

        log.debug("Access Key: {}",
                key == null || key.isBlank() ? "(empty)" : "(provided)");
        log.debug("City: {}", city);
        log.debug("Endpoint: {}", endpoint);

        return given()
                .spec(requestSpecification)
                .queryParams(query)
                .when()
                .get(endpoint);
    }

    public Response getWeatherForACity(String city, String endpoint) {
        return getWeatherForACityWithKey(city, endpoint, config.getApiKey());
    }

    public RestResponseInt<CurrentWeatherResponse> getWeatherForACityAsObject(
            String city, String endpoint) {

        Response response = getWeatherForACity(city, endpoint);

        return new RestResponse<>(
                CurrentWeatherResponse.class, response);
    }
}
