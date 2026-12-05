# Known API Defects

## Overview

This document records API validation defects identified during automated testing of the Restful Booker demonstration API.

Known-defect tests retain their original expected assertions and are categorized separately using the TestNG `known-defect` group.

## Defect Summary

| Defect ID | Test Case | Defect | Suggested Severity | Status |
|---|---|---|---|---|
| BUG_API_001 | TC_API_020 | Missing mandatory field returns HTTP 500 | Medium | Open |
| BUG_API_002 | TC_API_021 | Invalid price data type is accepted | High | Open |
| BUG_API_003 | TC_API_024 | Invalid booking date combinations accepted | Medium | Open |
| BUG_API_004 | TC_API_026 | Unsupported content type returns HTTP 500 | Medium | Open |
---

## BUG_API_001 — Missing mandatory field returns HTTP 500

- **Endpoint:** POST /booking
- **Environment:** Public Restful Booker API
- **Test Case:** TC_API_020
- **Detection Date:** 04 December 2026
- **Suggested Severity:** Medium
- **Suggested Priority:** P2
- **Status:** Open — observed during portfolio testing

### Steps to Reproduce

1. Generate a valid booking request.
2. Remove the mandatory lastname property.
3. Submit the POST request with application/json content type.
4. Verify the HTTP response status.

### Expected Result

The API should reject the invalid payload with an appropriate client-error response, such as HTTP 400 or 422.

### Actual Result

HTTP 500 Internal Server Error.

### Impact

Invalid client input results in a server-side error instead of a meaningful validation response.

### Automation Reference

BookingPayloadNegativeTest.verifyMissingMandatoryField()

---

## BUG_API_002 — Invalid price data type is accepted

- **Endpoint:** POST /booking
- **Environment:** Public Restful Booker API
- **Test Case:** TC_API_021
- **Detection Date:** 04 December 2026
- **Suggested Severity:** High
- **Suggested Priority:** P2
- **Status:** Open — observed during portfolio testing

### Steps to Reproduce

1. Generate a valid booking request.
2. Replace the numeric totalprice value with the string "invalid-price".
3. Submit the POST request with application/json content type.
4. Verify the HTTP response status and booking response.

### Expected Result

The API should reject the invalid numeric field with an appropriate client-error response.

### Actual Result

HTTP 200 OK.

The API returns a booking ID and represents totalprice as null.

### Response Evidence

The original execution returned booking ID 392 with totalprice set to null.

### Impact

Invalid booking information is accepted successfully, creating a potential data integrity issue.

### Automation Reference

BookingPayloadNegativeTest.verifyInvalidFieldDataType()

---

## BUG_API_003 — Invalid booking date combinations accepted

- **Endpoint:** POST /booking
- **Environment:** Public Restful Booker API
- **Test Case:** TC_API_024
- **Detection Date:** 05 December 2026
- **Suggested Severity:** Medium
- **Suggested Priority:** P2
- **Status:** Open — observed during portfolio testing

### Steps to Reproduce

1. Generate a valid booking request.
2. Set checkout before checkin or equal to checkin.
3. Submit the POST request with application/json content type.
4. Verify the HTTP response status and returned booking dates.

### Test Data and Observed Results

| Scenario | Checkin | Checkout | Expected | Actual |
|---|---|---|---|---|
| Checkout before checkin | 2026-12-12 | 2026-12-11 | HTTP 400/422 | HTTP 200 |
| Checkout equal to checkin | 2026-12-12 | 2026-12-12 | HTTP 400/422 | HTTP 200 |

### Actual Result

The API accepted both date combinations and returned successful booking responses.

The original execution returned booking IDs 1820 and 1833, respectively.

### Impact

Acceptance of inconsistent booking dates may affect booking duration calculations, availability management and downstream business operations.

### Business Rule Assumption

Checkout before checkin represents a logical date inconsistency.

Rejection of same-day checkout assumes a minimum overnight stay requirement. This requirement has not been independently confirmed against an approved business specification.

### Automation Reference

BookingPayloadNegativeTest.verifyInvalidBookingDates()

The test uses a TestNG DataProvider with two data sets and retains the expected client-error assertions.

Unexpected successful booking creation triggers best-effort cleanup with ownership verification.

---

## BUG_API_004 — Unsupported content type returns HTTP 500

- **Endpoint:** POST /booking
- **Environment:** Public Restful Booker API
- **Test Case:** TC_API_026
- **Detection Date:** 05 December 2026
- **Suggested Severity:** Medium
- **Suggested Priority:** P2
- **Status:** Open — observed during portfolio testing

### Steps to Reproduce

1. Generate a valid booking payload.
2. Set the request Content-Type header to text/plain.
3. Set the Accept header to application/json.
4. Submit the POST /booking request.
5. Verify the HTTP response status.

### Expected Result

The API should reject the unsupported request media type with HTTP 415 Unsupported Media Type.

### Actual Result

- HTTP Status: 500 Internal Server Error
- Response Body: Internal Server Error

### Impact

Improper handling of unsupported media types produces a server-error response instead of a meaningful client-error response. This may affect API consumer error handling, monitoring and troubleshooting.

### Automation Reference

BookingPayloadNegativeTest.verifyUnsupportedContentType()

The automated test retains the HTTP 415 assertion and is categorized under the known-defect group.

### Limitations

The expected response is based on standard HTTP semantics for unsupported media types. The exact backend root cause has not been investigated or confirmed.

---

## Known-Defect Execution Strategy

- Original validation assertions remain unchanged.
- Known-defect tests are assigned the TestNG known-defect group.
- Stable regression explicitly excludes known defects.
- Known defects can be executed independently for defect retesting.
- Full unrestricted regression continues to expose outstanding defects.
- Unexpected successful booking creation triggers best-effort cleanup with ownership verification.

A passing stable regression does not indicate that all known application defects have been resolved.

## Execution Commands

Stable regression:

`.\mvnw.cmd clean test "-DexcludedGroups=known-defect"`

Known-defect retesting:

`.\mvnw.cmd test "-Dgroups=known-defect"`

Full unrestricted execution:

`.\mvnw.cmd clean test`

## Limitations

The identified behaviours were observed against a shared public demonstration API. The expected validation responses represent desired API behaviour rather than an independently approved application specification.

Severity and priority are proposed assessments. The defects have not been submitted to or triaged by the application maintainers.

Backend root causes and permanent fixes remain outside the scope of this automation repository.

## Final A3 Verification

**Verification Date:** 06 December 2026

| Defect ID | Test Case | Invocations | Retest Result |
|---|---|---:|---|
| BUG_API_001 | TC_API_020 | 1 | Reproduced |
| BUG_API_002 | TC_API_021 | 1 | Reproduced |
| BUG_API_003 | TC_API_024 | 2 | Reproduced |
| BUG_API_004 | TC_API_026 | 1 | Reproduced |

### Execution Summary

- Stable regression: 27 passed, 0 failed.
- Known-defect retesting: 5 executed, 5 expected assertion failures.
- Total test invocations covered across both suites: 32.
- Documented API findings: 4.

All known-defect assertions remain unchanged.

The stable regression passed independently while all documented validation findings remained reproducible.

The API findings remain open. Backend root causes and application fixes have not been verified.
