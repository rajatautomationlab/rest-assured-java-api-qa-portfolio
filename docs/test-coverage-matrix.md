# API Test Coverage Matrix

Each row represents one TestNG test method. Invocations count the data provider rows for parameterized cases. The routes describe the operations each case verifies, with routine fixture setup and cleanup omitted.

The full suite covers 26 cases across 10 [test classes](../src/test/java/com/portfolio/api/tests), for 32 invocations. Stable regression covers 22 cases and 27 invocations. The four [documented defects](known-api-defects.md) account for the remaining five invocations.

| Test case | Scenario | HTTP method and route | TestNG groups | Invocations | Known defect |
|---|---|---|---|---:|---|
| `TC_API_001` | Health check | `GET /ping` | `smoke`, `regression` | 1 | — |
| `TC_API_002` | Valid authentication | `POST /auth` | `smoke`, `regression` | 1 | — |
| `TC_API_003` | Invalid password | `POST /auth` | `negative`, `regression` | 1 | — |
| `TC_API_004` | Retrieve booking IDs | `GET /booking` | `smoke`, `regression` | 1 | — |
| `TC_API_005` | Create and verify a booking | `POST /booking`<br>`GET /booking/{id}` | `regression` | 1 | — |
| `TC_API_006` | Retrieve booking by ID | `GET /booking/{id}` | `regression` | 1 | — |
| `TC_API_007` | Replace and verify booking details | `PUT /booking/{id}`<br>`GET /booking/{id}` | `regression` | 1 | — |
| `TC_API_008` | Partially update and verify booking details | `PATCH /booking/{id}`<br>`GET /booking/{id}` | `regression` | 1 | — |
| `TC_API_009` | Delete a booking and verify it is absent | `DELETE /booking/{id}`<br>`GET /booking/{id}` | `regression` | 1 | — |
| `TC_API_010` | Filter booking IDs by first and last name | `GET /booking` | `regression` | 1 | — |
| `TC_API_011` | Complete booking lifecycle | `POST /booking`<br>`GET, PUT, PATCH, DELETE /booking/{id}` | `regression`, `e2e` | 1 | — |
| `TC_API_012` | Validate the authentication response schema | `POST /auth` | `contract`, `regression` | 1 | — |
| `TC_API_013` | Validate the booking creation response schema | `POST /booking` | `contract`, `regression` | 1 | — |
| `TC_API_014` | Validate the booking retrieval response schema | `GET /booking/{id}` | `contract`, `regression` | 1 | — |
| `TC_API_015` | Validate the booking IDs response schema | `GET /booking` | `contract`, `regression` | 1 | — |
| `TC_API_016` | Retrieve a nonexistent booking | `GET /booking/{id}` | `negative`, `regression` | 1 | — |
| `TC_API_017` | Reject an unauthenticated update and verify booking state | `PUT /booking/{id}`<br>`GET /booking/{id}` | `negative`, `authorization`, `regression` | 1 | — |
| `TC_API_018` | Reject a partial update with an invalid token and verify booking state | `PATCH /booking/{id}`<br>`GET /booking/{id}` | `negative`, `authorization`, `regression` | 1 | — |
| `TC_API_019` | Reject an unauthenticated deletion and verify booking state | `DELETE /booking/{id}`<br>`GET /booking/{id}` | `negative`, `authorization`, `regression` | 1 | — |
| `TC_API_020` | Reject a booking missing the last name | `POST /booking` | `negative`, `regression`, `known-defect` | 1 | `BUG_API_001` |
| `TC_API_021` | Reject a booking with an invalid price type | `POST /booking` | `negative`, `regression`, `known-defect` | 1 | `BUG_API_002` |
| `TC_API_022` | Reject malformed JSON | `POST /booking` | `negative`, `regression` | 1 | — |
| `TC_API_023` | Create and retrieve bookings at representative positive prices | `POST /booking`<br>`GET /booking/{id}` | `boundary`, `data-driven`, `regression` | 4 | — |
| `TC_API_024` | Reject checkout before or equal to check-in | `POST /booking` | `negative`, `boundary`, `data-driven`, `regression`, `known-defect` | 2 | `BUG_API_003` |
| `TC_API_025` | Reject invalid username, empty username, or empty password | `POST /auth` | `negative`, `data-driven`, `regression` | 3 | — |
| `TC_API_026` | Reject an unsupported content type | `POST /booking` | `negative`, `regression`, `known-defect` | 1 | `BUG_API_004` |
