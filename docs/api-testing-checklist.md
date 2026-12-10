\# API Testing Checklist



A reusable checklist for functional, negative, security, and automated REST API testing.



\## 1. Functional Testing



\- \[ ] Verify supported HTTP methods.

\- \[ ] Validate expected HTTP status codes.

\- \[ ] Validate response body and headers.

\- \[ ] Verify response JSON schema.

\- \[ ] Validate CRUD operations.

\- \[ ] Verify filtering, sorting, and pagination.



\## 2. Negative and Boundary Testing



\- \[ ] Validate missing mandatory fields.

\- \[ ] Validate incorrect data types.

\- \[ ] Verify invalid resource IDs.

\- \[ ] Test empty and null values.

\- \[ ] Validate minimum and maximum field lengths.

\- \[ ] Verify unsupported HTTP methods.

\- \[ ] Validate malformed request payloads.

\- \[ ] Verify consistent error response structure.



\## 3. Authentication and Authorization



\- \[ ] Verify valid authentication credentials.

\- \[ ] Validate missing, invalid, and expired tokens.

\- \[ ] Verify role-based access restrictions.

\- \[ ] Verify unauthorized resource access is prevented.

\- \[ ] Ensure sensitive information is not exposed in responses.



\## 4. Data Integrity



\- \[ ] Verify request and response data consistency.

\- \[ ] Validate duplicate resource handling.

\- \[ ] Verify data persistence after successful operations.

\- \[ ] Validate idempotency where applicable.



\## 5. Performance and Reliability



\- \[ ] Validate response time against defined requirements.

\- \[ ] Verify rate-limiting behavior where applicable.

\- \[ ] Validate timeout and error-handling behavior.

\- \[ ] Verify API behavior under concurrent requests.



\## 6. Automation Best Practices



\- \[ ] Maintain reusable request and response specifications.

\- \[ ] Separate test data from test logic.

\- \[ ] Maintain independent and repeatable tests.

\- \[ ] Support environment-specific configuration.

\- \[ ] Avoid hardcoded credentials and sensitive information.

\- \[ ] Organize tests into smoke and regression groups.

\- \[ ] Generate actionable execution reports.

\- \[ ] Integrate automated tests with CI/CD pipelines.



\## Purpose



This checklist serves as a reference for designing API test scenarios, improving automation coverage, and reviewing REST API quality throughout the software testing lifecycle.



The checklist represents recommended testing coverage, not a claim that every listed scenario is currently automated in this repository.

