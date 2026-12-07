# REST Assured Java API QA Portfolio

A Java, REST Assured, and TestNG framework for the Restful Booker API. It covers authentication, booking CRUD and lifecycle, response contracts, negative cases, and data-driven boundaries. The same stable suite runs locally, in Docker, and in GitHub Actions.

## Technology Stack

| Technology | Version / Purpose |
|---|---|
| Java | Java 17 compilation target and verified runtime |
| REST Assured | 7.0.0 |
| TestNG | 7.11.0 |
| Jackson | 3.2.4 |
| Maven | 3.10.2 |
| Maven Wrapper | 3.3.4 |
| Maven Surefire | 3.5.4 |
| Allure | TestNG adapter 2.35.5, Maven plugin 3.1.0, report engine 2.39.0 |
| Logging | SLF4J 2.0.19 and Logback 1.6.8 |
| Git & GitHub | Version control |
| IntelliJ IDEA | Development environment |

## Framework Features

- Reusable API services, request specifications, and immutable request and response models.
- UUID-based booking data, persisted-state assertions, and ownership-checked cleanup.
- TestNG groups and Maven profiles for smoke, contract, stable regression, and defect retesting.
- Allure reports with environment metadata, defect categories, and sanitized HTTP attachments.
- Structured logs and opt-in class-level parallel regression.

## Application Under Test

**Restful Booker API**

- Base URL: https://restful-booker.herokuapp.com
- API Documentation: https://restful-booker.herokuapp.com/apidoc/index.html

## Framework Architecture

Tests own the assertions and call services for HTTP operations. Booking fixtures create and clean up their own data. The request specification adds the shared reporting filter, and a TestNG listener prepares Allure metadata and logs execution events. See the [architecture guide](docs/framework-architecture.md) for the request flow, package responsibilities, and execution boundaries.

## Automated Test Coverage

See the [API test coverage matrix](docs/test-coverage-matrix.md) for the routes, TestNG groups, invocation counts, and documented defects associated with each test case.

The [API test strategy](docs/test-strategy.md) explains which risks the suites cover, when to run them, and how to investigate failures.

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

Known-defect tests preserve their original validation assertions. The stable profile excludes the `known-defect` group, while the known-defect profile selects it explicitly.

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

On Linux or macOS, use `./mvnw` in place of `.\mvnw.cmd`. For example, run `./mvnw clean test -Pstable` from the project root.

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

## Environment Configuration

The framework resolves configuration in the following priority:

1. Java system properties
2. Environment variables
3. Defaults in [config.properties](src/test/resources/config/config.properties)

Supported environment variables:

- API_BASE_URL
- API_USERNAME
- API_PASSWORD

The default credentials belong to the publicly documented demonstration API. Real environment credentials should be supplied securely through environment variables.

## Verified Test Results

| Run | Environment | Executed | Passed | Failed | Skipped |
|---|---|---:|---:|---:|---:|
| Smoke | Docker, Java 17 | 3 | 3 | 0 | 0 |
| Stable regression | Docker, Java 17 | 27 | 27 | 0 | 0 |
| Stable regression | GitHub Actions, Java 17 | 27 | 27 | 0 | 0 |
| Known-defect retest | Docker, Java 17 | 5 | 0 | 5 | 0 |
| Known-defect retest | GitHub Actions, Java 17 | 5 | 0 | 5 | 0 |

The stable CI result is from the [post-merge workflow run](https://github.com/rajatautomationlab/rest-assured-java-api-qa-portfolio/actions/runs/47855098550). The known-defect runs reproduced four documented findings across five invocations. See the [defect documentation](docs/known-api-defects.md) for expected and observed responses.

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
- [x] A6 — Test strategy, coverage matrix and portfolio documentation

## Related QA Portfolio Projects

- [Playwright TypeScript QA Portfolio](https://github.com/rajatautomationlab/QA-GitHub-Portfolio)
- [Selenium Java TestNG QA Portfolio](https://github.com/rajatautomationlab/selenium-java-testng-qa-portfolio)

## License

[MIT License](LICENSE).
