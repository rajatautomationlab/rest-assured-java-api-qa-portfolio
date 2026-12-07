# Framework Architecture

The framework runs as a Maven test project. Maven Surefire starts TestNG, and the tests call the Restful Booker API through REST Assured. The [test strategy](test-strategy.md) explains what each suite is for, and the [coverage matrix](test-coverage-matrix.md) maps cases to routes and groups.

## Request and reporting flow

```mermaid
flowchart LR
    Maven["Maven Wrapper and Surefire"] --> TestNG
    TestNG --> Tests["Test methods and assertions"]
    Tests --> Services["API services"]
    Tests --> Fixture["Booking fixture"]
    Fixture --> Services
    Services --> Spec["RequestSpecFactory"]
    Config["ConfigManager"] --> Spec
    Spec --> Filter["AllureHttpFilter"]
    Filter --> API["Restful Booker API"]
    Filter --> Results["Allure results"]
    TestNG --> Listener["TestNG execution listener"]
    Listener --> Results
    Listener --> Logs["Logback console output"]
    Results --> Report["Allure HTML report"]
```

## Responsibilities

Paths for Java packages are relative to [`src/test/java/com/portfolio/api`](../src/test/java/com/portfolio/api).

| Package | Responsibility |
|---|---|
| `tests` | Select scenarios with TestNG groups and data providers. Validate HTTP responses, schemas, and persisted booking state. |
| `services`, `constants` | Assemble API calls using shared route constants. Return REST Assured responses to the caller for assertions. |
| `config`, `specs` | Resolve runtime settings and build request specifications. Configuration precedence is system properties, environment variables, then resource defaults. |
| `models` | Represent authentication and booking payloads as immutable Java records. |
| `testdata`, `utils` | Create UUID-based booking data, obtain authentication tokens, and manage booking fixtures. |
| `listeners`, `reporting` | Publish Allure environment and category files, log test lifecycle events, and attach sanitized HTTP summaries. |

## Fixture lifecycle

A booking test can open a `BookingFixture` in a try-with-resources block. The fixture obtains a token, creates the booking, and keeps the token and booking ID for that instance. Tests can compare API responses with the original or updated request model. On close, the fixture retrieves the booking and checks ownership before deleting it. A missing booking is already clean. Cleanup failures are surfaced, including as suppressed exceptions when there is already a primary failure.

## Execution and diagnostics

The [POM](../pom.xml) defines suite profiles. Sequential execution is the default. The opt-in parallel profile schedules classes concurrently in one test JVM, with two workers by default. Data providers remain sequential. Booking and token state belong to the individual fixture, so concurrent classes don't share booking IDs.

`RequestSpecFactory` registers the reporting filter on the base specification used by all three services. The filter forwards the exchange and adds a sanitized summary for the active Allure test. It records the route, status, and duration, redacts authentication bodies and sensitive header values, and summarizes recognized booking JSON fields by type.

TestNG discovers `AllureEnvironmentListener` through its [service registration](../src/test/resources/META-INF/services/org.testng.ITestNGListener). The listener writes environment metadata and category rules into the configured results directory once per execution. Surefire writes the test results, and the Allure Maven plugin builds HTML from the raw Allure results. The [README execution guide](../README.md#test-execution) covers local, Docker, and CI entry points.
