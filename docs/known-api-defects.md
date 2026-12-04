# Known API Defects

## Overview

This document records API validation defects identified during automated testing of the Restful Booker demonstration API.

Known-defect tests retain their original expected assertions and are categorized separately using the TestNG `known-defect` group.

## Defect Summary

| Defect ID | Test Case | Defect | Suggested Severity | Status |
|---|---|---|---|---|
| BUG_API_001 | TC_API_020 | Missing mandatory field returns HTTP 500 | Medium | Open |
| BUG_API_002 | TC_API_021 | Invalid price data type is accepted | High | Open |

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