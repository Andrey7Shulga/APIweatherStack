package steps;

import dto.request.City;
import dto.response.CurrentWeatherResponse;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weatherService.ApiCore;
import weatherService.Endpoints;
import weatherService.RestResponseInt;

import java.math.BigDecimal;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.junit.jupiter.api.Assertions.*;

public class MyStepdefs {

    private static final Logger log = LoggerFactory.getLogger(MyStepdefs.class);

    private final ApiCore apiCore;
    private Response response;
    private CurrentWeatherResponse currentWeatherResponse;


    public MyStepdefs() {
        apiCore = new ApiCore();
    }

    @Given("{string} city weather info received")
    public void cityWeatherInfoReceived(String city) {
        response = apiCore.getWeatherForACity(city, Endpoints.getCurrent());
    }

    @When("A request to endpoint {string} with key type {string} for {string} city has sent")
    public void aRequestToEndpointWithKeyTypeForCityHasSent(
        String endpoint, String keyType, String city
    ) {

        if ("missing".equalsIgnoreCase(keyType)) {
            response = apiCore.getWeatherForACityWithKey(city, endpoint, "");
        } else {
            response = apiCore.getWeatherForACity(city, endpoint);
        }
    }

    @When("Status code is equal {int}")
    public void status_code_is_equal(int int1) {
        log.debug("Status code: {}", response.statusCode());
        assertEquals(int1, response.statusCode(), "Invalid statusCode");
    }

    @When("Response of current weather has the expected Json schema from a file {string}")
    public void response_of_current_weather_has_the_expected_json_schema(String filePath) {
        log.debug("FilePath: {}", filePath);
        response.then().assertThat().body(matchesJsonSchemaInClasspath(filePath));
    }

    @Then("A value from jsonPath {string} is equal to {string}")
    public void a_value_from_json_path_is_equal_to(String path, String expected) {
        log.debug("JsoPath: {}", path);
        String actual = JsonPath.from(response.asString()).getString(path);
        assertEquals(expected, actual);
    }

    @Then("A response by {string} matches current weather object")
    public void aResponseMatchesCurrentWeatherObject(String city) {

        assertNotNull(response, "HTTP response must not be null");

        RestResponseInt<CurrentWeatherResponse> resp =
                new weatherService.RestResponse<>(CurrentWeatherResponse.class, response);

        currentWeatherResponse = resp.getBody();

        assertAll("Current weather response validation",

                () -> assertTrue(
                        resp.isSuccessful(),
                        "Unexpected HTTP status: " + resp.getStatusCode()
                ),

                () -> assertNotNull(
                        currentWeatherResponse,
                        "Weather response body must not be null"
                ),

                () -> assertNotNull(
                        currentWeatherResponse.location,
                        "Location must not be null"
                ),

                () -> assertEquals(
                        city,
                        currentWeatherResponse.location.name,
                        "City name mismatch"
                )
        );
    }

    @Then("Checking out the city {string} data")
    public void checkingOutTheCityData(String cityName) {

        City sevastopol = new City("Sevastopol", "Russia", "44.600", "33.533");
        City tokyo = new City("Tokyo", "Japan", "35.690", "139.692");
        City paris = new City("Paris", "France", "48.867", "2.333");
        City london = new City("London", "United Kingdom", "51.517", "-0.106");

        switch (cityName) {
            case "Sevastopol" -> checkAndLogDataDistinctions(sevastopol);
            case "Tokyo" -> checkAndLogDataDistinctions(tokyo);
            case "Paris" -> checkAndLogDataDistinctions(paris);
            case "London" -> checkAndLogDataDistinctions(london);
            default -> fail("No reference data for city: " + cityName);
        }
    }

    private void checkAndLogDataDistinctions(City city) {

        assertNotNull(currentWeatherResponse, "Weather response must not be null");
        assertNotNull(currentWeatherResponse.location, "Location must not be null");

        assertAll("City location: " + city.getName(),

                () -> assertEquals(
                        city.getName(),
                        currentWeatherResponse.location.name,
                        "City name mismatch"
                ),

                () -> assertEquals(
                        city.getCountry(),
                        currentWeatherResponse.location.country,
                        "Country mismatch"
                ),

                () -> assertEquals(
                        0,
                        new BigDecimal(city.getLat())
                                .compareTo(new BigDecimal(currentWeatherResponse.location.lat)),
                        "Latitude mismatch"
                ),

                () -> assertEquals(
                        0,
                        new BigDecimal(city.getLon())
                                .compareTo(new BigDecimal(currentWeatherResponse.location.lon)),
                        "Longitude mismatch"
                )
        );
    }
}