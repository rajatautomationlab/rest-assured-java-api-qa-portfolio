# REST Assured Java API QA Portfolio

A maintainable API test automation framework built using Java, REST Assured, TestNG, and Maven, demonstrating risk-based API testing, reusable framework components, and scalable automation practices.

## Project Overview

This project automates the Restful Booker API and demonstrates practical API testing techniques through a layered automation framework.

The framework is designed to support functional, integration, negative, contract, and regression testing as the project evolves.

## Technology Stack

| Technology | Version / Purpose |
|---|---|
| Java | Java 17 compilation target |
| REST Assured | 7.0.0 |
| TestNG | 7.11.0 |
| Jackson | 3.2.4 |
| Maven | 3.10.2 |
| Maven Wrapper | 3.3.4 |
| Maven Surefire | 3.5.4 |
| Git & GitHub | Version control |
| IntelliJ IDEA | Development environment |

## Framework Features

- Layered and modular framework architecture
- Centralized environment configuration
- Reusable HTTP request specifications
- Service-layer abstraction
- JSON request serialization
- Response status and body validation
- Positive and negative API testing
- TestNG group-based execution
- Cross-platform Maven Wrapper
- Build failure when no tests are executed
- Immutable Java Records for API request and response models
- Dynamic authentication token generation
- Complete booking CRUD automation
- UUID-based dynamic test data generation
- Independent test fixtures using AutoCloseable
- Automatic test data cleanup
- Persisted resource state validation
- End-to-end API business workflow testing

## Application Under Test

**Restful Booker API**

- Base URL: https://restful-booker.herokuapp.com
- API Documentation: https://restful-booker.herokuapp.com/apidoc/index.html

## Framework Architecture

```text
src/
└── test/
    ├── java/
    │   └── com/portfolio/api/
    │       ├── config/
    │       ├── constants/
    │       ├── models/
    │       │   ├── request/
    │       │   └── response/
    │       ├── specs/
    │       ├── services/
    │       ├── testdata/
    │       ├── utils/
    │       └── tests/
    │           ├── auth/
    │           ├── booking/
    │           ├── health/
    │           └── workflow/
    └── resources/
        └── config/
            └── config.properties
```

| Layer | Responsibility |
|---|---|
| Configuration | Environment and runtime configuration |
| Constants | Centralized API endpoints |
| Specifications | Reusable HTTP request configuration |
| Services | API request execution |
| Tests | Business and response assertions |
| Resources | External test configuration |

## Automated Test Coverage

| Test ID | Scenario | Method | Group |
|---|---|---|---|
| TC_API_001 | API health check | GET | Smoke, Regression |
| TC_API_002 | Valid authentication | POST | Smoke, Regression |
| TC_API_003 | Invalid authentication | POST | Negative, Regression |
| TC_API_004 | Retrieve booking IDs | GET | Smoke, Regression |
| TC_API_005 | Create booking | POST | Regression |
| TC_API_006 | Retrieve booking by ID | GET | Regression |
| TC_API_007 | Complete booking update | PUT | Regression |
| TC_API_008 | Partial booking update | PATCH | Regression |
| TC_API_009 | Delete booking | DELETE | Regression |
| TC_API_010 | Filter bookings by customer name | GET | Regression |
| TC_API_011 | Complete booking lifecycle | Multiple | E2E, Regression |

**Total automated test cases: 11**

## Getting Started

### Prerequisites

- Java 17 or higher
- Git
- Internet connectivity

Maven does not need to be installed separately because the repository includes Maven Wrapper.

### Clone the Repository

```bash
git clone https://github.com/rajatautomationlab/rest-assured-java-api-qa-portfolio.git
cd rest-assured-java-api-qa-portfolio
```

## Test Execution

### Windows

```powershell
.\mvnw.cmd clean test
```

### Linux / macOS

```bash
./mvnw clean test
```

### Group-Based Execution — Windows

```powershell
.\mvnw.cmd test "-Dgroups=smoke"
.\mvnw.cmd test "-Dgroups=negative"
.\mvnw.cmd test "-Dgroups=regression"
.\mvnw.cmd test "-Dgroups=e2e"
```

## Environment Configuration

The framework resolves configuration in the following priority:

1. Java system properties
2. Environment variables
3. Default config.properties file

Supported environment variables:

- API_BASE_URL
- API_USERNAME
- API_PASSWORD

The default credentials belong to the publicly documented demonstration API. Real environment credentials should be supplied securely through environment variables.

## Test Execution Results

Verified on December 4, 2026, using Windows 11, OpenJDK 25.0.2 and Maven Wrapper.

| Suite | Executed | Passed | Failed | Skipped |
|---|---:|---:|---:|---:|
| Full regression | 11 | 11 | 0 | 0 |
| Booking CRUD suite | 7 | 7 | 0 | 0 |
| Smoke suite | 3 | 3 | 0 | 0 |
| Negative suite | 1 | 1 | 0 | 0 |
| E2E suite | 1 | 1 | 0 | 0 |

The framework validates HTTP responses, business data, persisted resource state and complete booking lifecycle transitions.

Test execution uses dynamically generated data and independent fixtures with automated cleanup.

## Test Reports

Maven Surefire generates execution reports at:

```text
target/surefire-reports/
```

## API Behaviour and Known Limitations

- The health-check endpoint returns HTTP 201.
- Invalid authentication returns HTTP 200 with a rejection reason in the response body.
- The hosted demonstration API is a shared external environment and may experience availability or test data consistency issues.
- Java 17 target compilation has been verified on JDK 25; execution on a Java 17 runtime is pending.
- Structured logging and enhanced failure diagnostics are planned for a later phase.

### Resolved Content Negotiation Issue

During booking creation testing, the API returned HTTP 418 instead of the expected HTTP 200.

Request and response inspection identified that REST Assured expanded the JSON Accept header into multiple media types. Configuring an explicit application/json Accept header resolved the issue.

The fix was implemented centrally in the request specification and verified through isolated retesting and full regression execution.

## Project Roadmap

- [x] A1 — Framework foundation and initial API tests
- [x] A2 — Authentication, CRUD automation and data models
- [ ] A3 — Schema validation, boundary and negative testing
- [ ] A4 — Allure reporting, failure diagnostics and parallel execution
- [ ] A5 — Docker and GitHub Actions CI/CD
- [ ] A6 — Test strategy, coverage matrix and portfolio documentation

## Related QA Portfolio Projects

- [Playwright TypeScript QA Portfolio](https://github.com/rajatautomationlab/QA-GitHub-Portfolio)
- [Selenium Java TestNG QA Portfolio](https://github.com/rajatautomationlab/selenium-java-testng-qa-portfolio)

## License

MIT License.