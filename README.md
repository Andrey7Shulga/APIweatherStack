# APIweatherStack

## Overview

`APIweatherStack` is a Java-based API automation testing project for the [WeatherStack API](https://weatherstack.com/).

The project validates current-weather API responses, HTTP status codes, response data, JSON structure, and negative API behavior. It combines REST Assured for HTTP testing, Cucumber for BDD scenarios, JUnit 5 for test execution, and Allure for reporting.

## Tech Stack

| Technology | Version / Purpose |
|---|---|
| Java | 21 |
| Maven | Build and dependency management |
| REST Assured | 4.4.0 — REST API requests and assertions |
| JUnit Jupiter | 5.14.2 — test framework |
| Cucumber | 7.34.7 — BDD scenarios |
| Allure Java adapters | 2.35.6 — test reporting integration |
| Allure Commandline | 2.46.2 — report generation |
| JSON Schema Validator | Response contract validation |
| Jackson | JSON serialization/deserialization support |
| Awaitility | Asynchronous condition waiting |
| Lombok | Boilerplate reduction where used |

## Project Structure

The project is organized into application code, test infrastructure, and test resources. The main components include:

```text
APIweatherStack/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── config/
│   │   │   │   └── WeatherstackConfig.java
│   │   │   ├── dto/
│   │   │   │   ├── request/
│   │   │   │   └── response/
│   │   │   ├── filters/
│   │   │   │   ├── RequestLoggingFilter.java
│   │   │   │   ├── ResponseLoggingFilter.java
│   │   │   │   └── SafeLoggingPrintStream.java
│   │   │   └── weatherService/
│   │   │       ├── ApiCore.java
│   │   │       ├── Endpoints.java
│   │   │       ├── RequestSpec.java
│   │   │       ├── RestResponse.java
│   │   │       └── RestResponseInt.java
│   │   └── resources/
│   │       ├── configuration.properties
│   │       └── logback.xml
│   └── test/
│       ├── java/
│       │   ├── filters/
│       │   │   └── AllureRestAssuredFilter.java
│       │   ├── runners/
│       │   │   └── TestRunner.java
│       │   ├── steps/
│       │   │   └── MyStepdefs.java
│       │   └── ...Test.java
│       └── resources/
│           ├── features/
│           │   └── wheather.feature
│           ├── currentWeatherJsonSchema.json
│           ├── cucumber.properties
│           └── junit-platform.properties
├── pom.xml
└── README.md
```

## Configuration and API Key

The WeatherStack API key is supplied through the `WEATHERSTACK_API_KEY` environment variable. It must not be committed to the repository or stored in `configuration.properties`.

### Set the environment variable

Linux / macOS:

```bash
export WEATHERSTACK_API_KEY="your_api_key"
```

For a single Maven command:

```bash
WEATHERSTACK_API_KEY="your_api_key" mvn test
```

Check whether the variable is set without printing the secret:

```bash
if [ -n "$WEATHERSTACK_API_KEY" ]; then
  echo "WEATHERSTACK_API_KEY is set"
else
  echo "WEATHERSTACK_API_KEY is missing"
fi
```

`WeatherstackConfig` loads non-sensitive application properties from `src/main/resources/configuration.properties` and obtains the API key from the environment. The properties file contains settings such as the API base URI and the JSON `Accept` header; it does not contain the credential.

If the API key is missing, configuration validation fails rather than silently proceeding with an unauthenticated request.

## Maven Configuration

The `pom.xml` is responsible for dependency management, Java compilation, test execution, and Allure report generation.

Its main configuration areas are:

- **Properties** — central versions and Java compiler release.
- **Dependency management (BOMs)** — aligned versions for JUnit, Cucumber, and Allure dependencies.
- **Dependencies** — REST Assured modules, JUnit Jupiter, Cucumber, Allure adapters, JSON Schema validation, and supporting libraries.
- **Maven Compiler Plugin** — compiles the project for Java 21.
- **Maven Surefire Plugin** — runs tests using the JUnit Platform.
- **AspectJ Weaver** — supports the configured test instrumentation.
- **Allure Maven Plugin** — generates and serves Allure reports using Allure Commandline 2.46.2.

The Allure Java adapter version and Allure Commandline version are configured separately: the adapters use 2.35.6, while the report generator uses 2.46.2.

## Architecture

### WeatherstackConfig

Centralizes application configuration. It reads the API base URI and request header settings from the properties file and retrieves the API key from `WEATHERSTACK_API_KEY`.

### RequestSpec

Builds the shared REST Assured request specification, including the base URI, headers, authentication parameter, and configured logging filters.

### ApiCore

Provides the common API request execution layer. It uses the shared request specification and accepts additional REST Assured filters through a `Filter... additionalFilters` argument. This allows test-specific filters, such as the Allure integration, to be added without introducing an Allure dependency into production request code.

### Response handling and DTOs

The response wrapper (`RestResponse` / `RestResponseInt`) provides a common way to access the HTTP response and deserialize its body into response DTOs.

DTOs keep API data structures separate from the request execution and step-definition logic. The project includes city reference data and a current-weather response model.

## Logging and Filters

The project separates HTTP logging from test reporting.

### RequestLoggingFilter

Logs outgoing HTTP request details to help diagnose request construction and API issues.

### ResponseLoggingFilter

Logs HTTP response details, including the response status and payload information.

### SafeLoggingPrintStream

Provides safe output for HTTP logging by masking the WeatherStack API key in the `access_key` query parameter. Logs can retain useful request details without exposing the credential.

Example of the masked parameter:

```text
access_key=***
```

### AllureRestAssuredFilter

This filter is kept in test sources. It attaches HTTP request and response information to the Allure results. Sensitive values are masked before being included in report attachments.

Keeping the Allure filter outside `src/main` prevents the application request layer from depending directly on the reporting framework.

## Test Coverage

Cucumber scenarios are defined in `src/test/resources/features/wheather.feature`.

The current feature suite covers eight scenarios, including:

### Positive coverage

- Retrieving current weather information for Paris.
- Verifying the successful HTTP status.
- Validating the response against `currentWeatherJsonSchema.json`.
- Checking city data for London, Paris, and Tokyo.
- Comparing the returned city name, country, latitude, and longitude with reference data.

### Negative coverage

- Sending a request without an API key.
- Sending a request with an empty city query.
- Calling an invalid API endpoint.
- Sending a bulk city query that is not supported by the configured API plan.

The scenarios validate both HTTP status codes and expected API error information.

## JSON Schema Validation

`src/test/resources/currentWeatherJsonSchema.json` describes the expected structure of the current-weather response.

The Cucumber steps use REST Assured JSON Schema validation (`matchesJsonSchemaInClasspath`) to check the response contract. This helps detect missing, unexpected, or incorrectly typed response fields.

## Unit Tests

`WeatherstackConfigTest` contains focused tests for the configuration component:

- `shouldLoadBaseUri()` — verifies that the configured API base URI is loaded correctly.
- `shouldLoadAcceptHeader()` — verifies that the expected `Accept` header value is loaded.

These tests run locally and do not require an HTTP request to WeatherStack or consume API quota.

The project intentionally prioritizes meaningful configuration and API contract checks over adding tests for trivial getters or simple data holders.

## Running the Tests

Set `WEATHERSTACK_API_KEY` before running scenarios that require authentication.

### Compile production and test code

```bash
mvn test-compile
```

### Run all tests

```bash
mvn test
```

### Run the Cucumber suite

```bash
mvn -Dtest=TestRunner test
```

### Run Cucumber in dry-run mode

```bash
mvn -Dtest=TestRunner -Dcucumber.execution.dry-run=true test
```

Dry-run checks scenario discovery and step-definition matching without executing the step code or sending requests to the WeatherStack API.

### Run one Cucumber scenario

```bash
mvn -Dtest=TestRunner '-Dcucumber.filter.name=^Authorized user is capable of getting weather info of a given city$' test
```

## Allure Reports

Allure collects test execution results and HTTP request/response attachments.

### Generate the report

```bash
mvn allure:report
```

The generated HTML report is available under:

```text
target/site/allure-maven-plugin/
```

### Generate and open the report locally

```bash
mvn allure:serve
```

The Maven plugin generates the report and starts a local web server.

## Security Notes

- Keep `WEATHERSTACK_API_KEY` outside source control.
- Do not put API credentials in `configuration.properties`, feature files, test data, or README examples.
- Do not print the actual API key in terminal output or CI logs.
- HTTP logging and Allure attachments use masking to reduce the risk of credential exposure.
- If a credential is accidentally committed or exposed, rotate it in the WeatherStack account and remove the exposed value from the repository history where appropriate.

## Project Goals

- Provide maintainable API automation infrastructure.
- Validate API functionality and response contracts.
- Cover positive and negative API scenarios.
- Separate application infrastructure from test-specific reporting.
- Protect authentication credentials in logs and reports.
- Produce readable test execution results through Allure.
