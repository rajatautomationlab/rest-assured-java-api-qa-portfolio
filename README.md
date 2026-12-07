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
- JSON Schema-based API contract validation
- Negative payload and authorization testing
- Data-driven testing using TestNG DataProvider
- Price boundary and booking date validation
- Unsupported media type validation
- Known-defect isolation and independent defect retesting
- Ownership-based cleanup of unexpectedly created test resources

## Application Under Test

**Restful Booker API**

- Base URL: https://restful-booker.herokuapp.com
- API Documentation: https://restful-booker.herokuapp.com/apidoc/index.html

## Framework Architecture

```text
rest-assured-java-api-qa-portfolio/
├── docs/
│   └── known-api-defects.md
├── src/
│   └── test/
│       ├── java/
│       │   └── com/portfolio/api/
│       │       ├── config/
│       │       ├── constants/
│       │       ├── models/
│       │       │   ├── request/
│       │       │   └── response/
│       │       ├── specs/
│       │       ├── services/
│       │       ├── testdata/
│       │       ├── utils/
│       │       └── tests/
│       │           ├── auth/
│       │           ├── booking/
│       │           ├── boundary/
│       │           ├── contract/
│       │           ├── health/
│       │           ├── negative/
│       │           └── workflow/
│       └── resources/
│           ├── config/
│           │   └── config.properties
│           └── schemas/
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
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
| TC_API_012 | Authentication response schema | POST | Contract, Regression |
| TC_API_013 | Create booking response schema | POST | Contract, Regression |
| TC_API_014 | Retrieve booking response schema | GET | Contract, Regression |
| TC_API_015 | Booking IDs response schema | GET | Contract, Regression |
| TC_API_016 | Retrieve nonexistent booking | GET | Negative, Regression |
| TC_API_017 | Update booking without authentication | PUT | Negative, Authorization, Regression |
| TC_API_018 | Partial update with invalid token | PATCH | Negative, Authorization, Regression |
| TC_API_019 | Delete booking without authentication | DELETE | Negative, Authorization, Regression |
| TC_API_020 | Missing mandatory booking field | POST | Negative, Known-defect |
| TC_API_021 | Invalid booking field data type | POST | Negative, Known-defect |
| TC_API_022 | Malformed JSON request | POST | Negative, Regression |
| TC_API_023 | Data-driven price boundary testing | POST, GET | Boundary, Data-driven, Regression |
| TC_API_024 | Invalid booking date combinations | POST | Boundary, Negative, Data-driven, Known-defect |
| TC_API_025 | Data-driven invalid authentication | POST | Negative, Data-driven, Regression |
| TC_API_026 | Unsupported content type | POST | Negative, Known-defect |

### Coverage Summary

| Metric | Count |
|---|---:|
| Unique automated test cases | 26 |
| Total test invocations | 32 |
| Stable unique test cases | 22 |
| Stable test invocations | 27 |
| Known-defect test invocations | 5 |
| Documented API findings | 4 |

Parameterized tests execute multiple data sets through TestNG DataProvider.

Price testing includes exploratory positive integer edge values rather than officially specified business limits.

Known-defect tests preserve their original validation assertions and are excluded only from the stable regression suite.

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

### Maven Profiles

Run these from the project root in PowerShell:

```powershell
.\mvnw.cmd clean test -Psmoke
.\mvnw.cmd clean test -Pstable
.\mvnw.cmd clean test -Pcontract
.\mvnw.cmd clean test -Pknown-defect
```

The group-based commands below remain available. Stable regression excludes the documented API defects. The known-defect profile preserves assertion failures and their Maven exit status.

### Opt-in Parallel Regression

```powershell
.\mvnw.cmd clean test allure:report "-Pstable,parallel"
```

Tests run sequentially by default. The parallel profile runs classes concurrently with two threads by default. Set `-Dqa.parallel.threads=<count>` to override that count. Methods and data providers in each class run sequentially. Each booking fixture owns its booking ID and token and verifies resource ownership during cleanup. Use a conservative thread count against the shared demonstration API.

The A4 verification on 6 December 2026 ran the same 27 stable invocations in both modes. All passed, and the Allure Timeline showed overlapping tests on two workers in the parallel run. Surefire measured 39.99 seconds sequentially and 23.71 seconds in parallel in this run. Timings depend on the shared API and network conditions.

### Stable Regression — Windows

```powershell
.\mvnw.cmd clean test "-DexcludedGroups=known-defect"
```

### Stable Regression — Linux / macOS

```bash
./mvnw clean test "-DexcludedGroups=known-defect"
```

### Group-Based Execution — Windows

```powershell
.\mvnw.cmd test "-Dgroups=smoke"
.\mvnw.cmd test "-Dgroups=contract"
.\mvnw.cmd test "-Dgroups=negative" "-DexcludedGroups=known-defect"
.\mvnw.cmd test "-Dgroups=regression" "-DexcludedGroups=known-defect"
.\mvnw.cmd test "-Dgroups=boundary" "-DexcludedGroups=known-defect"
.\mvnw.cmd test "-Dgroups=data-driven" "-DexcludedGroups=known-defect"
.\mvnw.cmd test "-Dgroups=authorization"
.\mvnw.cmd test "-Dgroups=e2e"
```

### Known-Defect Retesting

```powershell
.\mvnw.cmd test "-Dgroups=known-defect"
```

Known-defect execution is expected to fail while the documented API validation findings remain reproducible.

### Full Unrestricted Execution

```powershell
.\mvnw.cmd clean test
```

This command includes all test cases, including known defects, and may result in a failed Maven build.

For details, see [Known API Defects](docs/known-api-defects.md).

## Docker Execution

Start Docker Desktop in Linux container mode. From the project root in PowerShell, build the image and run stable regression:

```powershell
docker build -t rest-assured-api-qa:local .

$reportDir = (New-Item -ItemType Directory -Path ".\target\docker-stable-$(Get-Date -Format 'yyyyMMdd-HHmmss')").FullName
docker run --rm --mount "type=bind,source=$reportDir,target=/work/target" rest-assured-api-qa:local
"Container exit code: $LASTEXITCODE"
```

The image uses Eclipse Temurin Java 17 and the Maven Wrapper. By default, it runs stable regression and generates the Allure HTML report when tests pass. The bind mount keeps Surefire reports, raw Allure results, and the generated report on the host after the container exits.

To run a different profile, pass Maven arguments after the image name:

```powershell
docker run --rm rest-assured-api-qa:local test -Psmoke
```

Use a separate mounted output directory for each run whose reports you want to keep. If you set API overrides in your shell, pass the relevant variables with `--env API_BASE_URL`, `--env API_USERNAME`, and `--env API_PASSWORD` before the image name. Keep credential values out of the Dockerfile.

## GitHub Actions

- **API Stable Regression** runs on pull requests targeting `main` and pushes to `main`. It uses Temurin Java 17 and runs `./mvnw -B -ntp test -Pstable`. A test failure fails the job.
- **API Known-Defect Retest** runs on demand from **Actions → API Known-Defect Retest → Run workflow**. It runs `-Pknown-defect`. Expect five assertion failures if the documented findings still reproduce.

Both workflows generate an Allure report when test results exist and upload available reports even after test failures. Download `stable-regression-reports` or `known-defect-reports` from the run's **Artifacts** section and extract the entire ZIP. The browser report is under `site/allure-maven-plugin/`. The `allure-results/` directory contains raw report data and attachments.

To view the downloaded report with Python installed, open a terminal in the extracted `site/allure-maven-plugin/` directory and run:

```powershell
python -m http.server 8000 --bind 127.0.0.1
```

Open `http://127.0.0.1:8000/` in your browser. Press `Ctrl+C` in the terminal when done.

A5 verification confirmed 27 stable passes in Docker and GitHub Actions on Java 17. The known-defect suite reproduced five documented assertion failures in both environments. Docker returned exit code `1` for that run, and GitHub Actions uploaded its Surefire and Allure reports.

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

Latest A3 verification: 06 December 2026.

Execution environment: Windows 11, OpenJDK 25.0.2 and Maven Wrapper.

| Suite | Executed | Passed | Failed | Skipped |
|---|---:|---:|---:|---:|
| Stable regression | 27 | 27 | 0 | 0 |
| Stable boundary suite | 4 | 4 | 0 | 0 |
| Stable negative suite | 9 | 9 | 0 | 0 |
| Data-driven authentication | 3 | 3 | 0 | 0 |
| Known-defect retesting | 5 | 0 | 5 | 0 |

**Stable regression pass rate: 100%**

All four documented API findings were reproduced across five known-defect test invocations.

Stable regression excludes known-defect tests without modifying their original assertions.

The reported suites overlap and their individual execution counts should not be added together.

### Known API Findings

| Defect ID | Finding | Expected HTTP | Actual HTTP |
|---|---|---|---|
| BUG_API_001 | Missing mandatory field | 400/422 | 500 |
| BUG_API_002 | Invalid price data type | 400/422 | 200 |
| BUG_API_003 | Invalid booking date combinations | 400/422 | 200 |
| BUG_API_004 | Unsupported content type | 415 | 500 |

See the [defect documentation](docs/known-api-defects.md) for reproduction steps, observed behaviour, suggested severity and business impact.

The expected validation behaviours are portfolio testing expectations and have not been formally approved by the application maintainers.

## Test Reports

Maven Surefire generates execution reports at:

```text
target/surefire-reports/
```

Generate and open the Allure report:

```powershell
.\mvnw.cmd clean test allure:report -Pstable
.\mvnw.cmd allure:serve
```

Allure writes raw results to `target/allure-results/` and the generated report to `target/site/allure-maven-plugin/`. TestNG publishes environment metadata and the known-defect category rules at execution start. Each HTTP attachment shows the route, status, duration, and a sanitized summary. Authentication bodies, sensitive headers, and raw booking values are excluded from attachments.

For a report that preserves the documented assertion failures, use the following diagnostic command and review the actual report counts:

```powershell
.\mvnw.cmd clean test allure:report -Pknown-defect "-Dmaven.test.failure.ignore=true"
```

Each clean run replaces the previous build output. Copy a report before running another clean build if you need both for comparison.

### Diagnostic Logs

Logback writes console records with a timestamp, thread, log level, and event fields. Test events include method, case ID, outcome, duration, and argument count when available. Failure and cleanup records include the exception type. Set `-Dqa.log.level=DEBUG` to include test starts and HTTP method, route, status, and timing. The framework logs exclude argument values, credentials, HTTP headers, and payloads.

## API Behaviour and Known Limitations

- The health-check endpoint returns HTTP 201.
- Invalid authentication returns HTTP 200 with a rejection reason in the response body.
- The hosted demonstration API is a shared external environment and may experience availability or test data consistency issues.
- Compilation and test execution on Eclipse Temurin Java 17 were verified in Linux Docker containers and GitHub Actions.

### Resolved Content Negotiation Issue

During booking creation testing, the API returned HTTP 418 instead of the expected HTTP 200.

Request and response inspection identified that REST Assured expanded the JSON Accept header into multiple media types. Configuring an explicit application/json Accept header resolved the issue.

The fix was implemented centrally in the request specification and verified through isolated retesting and full regression execution.

## Project Roadmap

- [x] A1 — Framework foundation and initial API tests
- [x] A2 — Authentication, CRUD automation and data models
- [x] A3 — Schema validation, boundary and negative testing
- [x] A4 — Allure reporting, failure diagnostics and parallel execution
- [x] A5 — Docker and GitHub Actions CI/CD
- [ ] A6 — Test strategy, coverage matrix and portfolio documentation

## Related QA Portfolio Projects

- [Playwright TypeScript QA Portfolio](https://github.com/rajatautomationlab/QA-GitHub-Portfolio)
- [Selenium Java TestNG QA Portfolio](https://github.com/rajatautomationlab/selenium-java-testng-qa-portfolio)

## License

MIT License.
