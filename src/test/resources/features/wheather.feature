Feature: End to End Test for WeatherStack API
  API documentation - https://weatherstack.com/documentation

  Scenario: Authorized user is capable of getting weather info of a given city
    Given "Paris" city weather info received
    Then Status code is equal 200
    And Response of current weather has the expected Json schema from a file "currentWeatherJsonSchema.json"
    And A value from jsonPath "location.name" is equal to "Paris"

  Scenario Outline: Checking weather info data
    Given "<city>" city weather info received
    When A response by "<city>" matches current weather object
    Then Checking out the city "<city>" data

    Examples:
      | city       |
      | London     |
      | Paris      |
      | Tokyo      |

  Scenario: Checking response when API key is missing
    When A request to endpoint "current" with key type "missing" for "Tokyo" city has sent
    Then Status code is equal 401
    Then A value from jsonPath "message" is equal to "No API key found in request"

  Scenario Outline: Checking negative scenarios
    When A request to endpoint "<endpoint>" with key type "<keyType>" for "<city>" city has sent
    Then Status code is equal <status>
    Then A value from jsonPath "error.code" is equal to "<code>"
    Then A value from jsonPath "error.type" is equal to "<text>"

    Examples:
      | endpoint     | keyType    | city                     | status | code | text                               |
      | current      | configured |                          | 400    | 601  | missing_query                      |
      | currentFalse | configured | Tokyo                    | 404    | 103  | invalid_api_function               |
      | current      | configured | London;Singapur;Shanghai | 400    | 604  | bulk_queries_not_supported_on_plan |
