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
    │       ├── specs/
    │       ├── services/
    │       └── tests/
    │           ├── auth/
    │           └── health/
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

| Test ID | Scenario | Method | Endpoint | Group |
|---|---|---|---|---|
| TC_API_001 | Verify API health | GET | /ping | Smoke, Regression |
| TC_API_002 | Valid authentication | POST | /auth | Smoke, Regression |
| TC_API_003 | Invalid authentication | POST | /auth | Negative, Regression |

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

Verified on December 4, 2026, using Windows 11 and OpenJDK 25.0.2.

| Suite | Executed | Passed | Failed | Skipped |
|---|---:|---:|---:|---:|
| Smoke | 2 | 2 | 0 | 0 |
| Negative | 1 | 1 | 0 | 0 |
| Regression | 3 | 3 | 0 | 0 |
| Maven Wrapper execution | 3 | 3 | 0 | 0 |

Three unique test cases and nine successful test invocations across four verification runs.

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

## Project Roadmap

- [x] A1 — Framework foundation and initial API tests
- [ ] A2 — Authentication, CRUD automation and data models
- [ ] A3 — Schema validation, boundary and negative testing
- [ ] A4 — Allure reporting, failure diagnostics and parallel execution
- [ ] A5 — Docker and GitHub Actions CI/CD
- [ ] A6 — Test strategy, coverage matrix and portfolio documentation

## Related QA Portfolio Projects

- [Playwright TypeScript QA Portfolio](https://github.com/rajatautomationlab/QA-GitHub-Portfolio)
- [Selenium Java TestNG QA Portfolio](https://github.com/rajatautomationlab/selenium-java-testng-qa-portfolio)

## License

MIT License.