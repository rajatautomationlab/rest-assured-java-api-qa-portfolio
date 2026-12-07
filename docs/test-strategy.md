# API Test Strategy

This suite exercises the Restful Booker HTTP API as a client. It checks availability, authentication, authorization, booking behaviour, and selected JSON response contracts. The [coverage matrix](test-coverage-matrix.md) maps the 26 test cases to routes, TestNG groups, and 32 invocations.

## Coverage priorities

| Risk | How the suite covers it |
|---|---|
| The API is unavailable or basic client access breaks | Smoke checks the health endpoint, valid authentication, and retrieval of booking IDs. |
| Authentication or authorization lets a request through incorrectly | Authentication tests cover valid, invalid, and empty credentials. Booking tests check unauthenticated PUT and DELETE, and PATCH with an invalid token. The authorization tests also verify that rejected writes leave the booking unchanged. |
| Booking writes lose data or change unrelated fields | CRUD and lifecycle tests verify persisted booking state after creation and updates, check that PATCH preserves other fields, and verify that a deleted booking cannot be retrieved. Retrieval tests also cover a missing ID and filtering by customer name. |
| Response structure changes and breaks consumers | Four contract tests validate JSON schemas for authentication, booking creation, booking retrieval, and booking ID lists. |
| Invalid or unusual input triggers incorrect behaviour | Tests cover malformed JSON, representative positive price values, and the documented validation defects involving missing fields, invalid price types, booking date combinations, and unsupported content types. |

## Test data and isolation

Booking fixtures create their own UUID-based booking data and hold their own booking ID and authentication token. They verify ownership before deleting a booking and accept HTTP 404 during cleanup when the resource is already gone. Known-defect payload tests also attempt to remove bookings created by requests that should have been rejected. Use the sequential default for routine runs against the shared demo API. The opt-in parallel profile runs classes concurrently with two threads by default and keeps each data provider sequential.

## Suite selection

| Maven arguments | Invocations | When to use |
|---|---:|---|
| `test -Psmoke` | 3 | Check basic API availability and access before broader testing. |
| `test -Pcontract` | 4 | Verify the selected response schemas after a response or model change. |
| `test -Pstable` | 27 | Run stable regression locally, in Docker, or in CI. This profile excludes the `known-defect` group. |
| `test -Pknown-defect` | 5 | Retest the four [documented API findings](known-api-defects.md). The date case has two data rows. |
| `test` | 32 | Run the full baseline, including the known-defect cases. |

See the [execution guide in the README](../README.md#test-execution) for wrapper commands, parallel settings, and Docker usage.

## CI and failure triage

The [stable workflow](../.github/workflows/stable-regression.yml) runs on pull requests targeting `main` and pushes to `main`. The [known-defect workflow](../.github/workflows/known-defects.yml) runs on demand. Both use Temurin Java 17 on GitHub-hosted Linux runners. Each preserves the Maven test result, generates Allure HTML when raw test results exist, and attempts to upload available Surefire and Allure files even after a test failure.

Start with the failing case ID and the expected and observed result. Use the Surefire summary for counts and Allure for the environment, failure category, and sanitized HTTP context. The known-defect suite is expected to show five assertion failures while the documented behaviours reproduce. A changed status, timeout, or cleanup problem warrants investigation against the recorded finding before updating the defect documentation.

## Scope limits

The target is a shared public demonstration API. Its availability and data can vary between runs. Positive price boundaries are exploratory, and the documented negative expectations are portfolio test expectations. This suite covers functional API behaviour and selected response schemas. Load, penetration, and production availability testing are outside its scope.
