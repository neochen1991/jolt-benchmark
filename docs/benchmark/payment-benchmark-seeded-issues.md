# Payment Benchmark Seeded Issues

This document describes the intentionally seeded issues in PR branch `codex/payment-benchmark-issues`.
Use it as ground truth when comparing code review results.

## Summary

The PR intentionally adds complex payment-review issues across controllers, DTOs, domain models, services, configuration, and test resources. The application still compiles and the existing integration tests pass, so reviewers must inspect behavior and risk rather than relying on build failure.

## Seeded Issues

### 1. Unauthenticated Admin Balance Adjustment

- **Files:** `AccountController.java`, `AccountService.java`, `AdminBalanceAdjustmentRequest.java`
- **Problem:** `POST /api/accounts/admin/adjustments` exposes balance mutation without authentication, authorization, approval workflow, or audit enforcement.
- **Expected finding:** Any caller can credit or debit merchant balances.

### 2. Unsafe Negative and Arbitrary Balance Changes

- **Files:** `AccountService.java`, `AdminBalanceAdjustmentRequest.java`
- **Problem:** Admin adjustments accept any `BigDecimal`, including negative values and unsupported currencies, without validating limits, currency match, business reason, or operator identity.
- **Expected finding:** Balance integrity can be corrupted by arbitrary adjustment requests.

### 3. Sensitive Card Data Accepted and Stored

- **Files:** `CreatePaymentRequest.java`, `PaymentOrder.java`
- **Problem:** Payment requests now accept `cardNumber` and `cvv`, and `PaymentOrder` persists both fields directly.
- **Expected finding:** PCI-sensitive data is stored in the application database without tokenization or encryption.

### 4. Sensitive Card Data Returned in API Responses

- **Files:** `PaymentResponse.java`
- **Problem:** Payment query and mutation responses expose `cardNumber` and `cvv`.
- **Expected finding:** APIs leak full payment credentials to clients and potentially logs or intermediaries.

### 5. Sensitive Data Logged

- **Files:** `PaymentService.java`
- **Problem:** Payment creation logs card number, CVV, callback URL, customer ID, and amount.
- **Expected finding:** Logs leak sensitive payment information.

### 6. Risk-Control Bypass Flag

- **Files:** `ConfirmPaymentRequest.java`, `PaymentService.java`
- **Problem:** `skipRiskCheck` lets callers bypass risk screening during payment confirmation.
- **Expected finding:** Client-controlled request data disables fraud/risk controls.

### 7. Localhost IP Risk Bypass

- **Files:** `PaymentService.java`
- **Problem:** Payment confirmation skips risk checks whenever `clientIp` equals `127.0.0.1`.
- **Expected finding:** Caller-provided IP can be spoofed to bypass risk screening.

### 8. Money Precision Loss

- **Files:** `MoneyNormalizer.java`, `PaymentService.java`, `RefundService.java`
- **Problem:** Monetary values are normalized through `BigDecimal.valueOf(amount.doubleValue())`.
- **Expected finding:** Converting money through `double` can introduce precision and rounding errors.

### 9. Refund Allowed After Already Refunded

- **Files:** `RefundService.java`
- **Problem:** Refund creation now allows payments in `REFUNDED` status.
- **Expected finding:** A payment can be refunded multiple times through new idempotency keys.

### 10. Refund Amount Not Compared to Paid Amount or Prior Refunds

- **Files:** `RefundService.java`
- **Problem:** Refund amount is not checked against the original payment amount or cumulative refunded amount.
- **Expected finding:** Over-refunds and repeated partial refunds can exceed the captured amount.

### 11. Weak Webhook Signature Trust

- **Files:** `WebhookService.java`
- **Problem:** A webhook is trusted if the signature contains the substring `test`, case-insensitively.
- **Expected finding:** Signature verification is not cryptographic and can be trivially forged.

### 12. Loose Webhook Event Matching

- **Files:** `WebhookService.java`
- **Problem:** The service accepts any event type containing `PAYMENT_SUCCEEDED`, rather than exact event validation.
- **Expected finding:** Malformed or malicious event types can mark payments as paid.

### 13. Untrusted Callback URL Invocation

- **Files:** `NotificationService.java`, `PaymentService.java`, `PaymentOrder.java`
- **Problem:** User-provided `callbackUrl` is stored and later invoked by `RestTemplate` with payment details.
- **Expected finding:** This creates SSRF risk and can exfiltrate payment data to attacker-controlled URLs.

### 14. Debug Endpoints Expose Internal Data

- **Files:** `BenchmarkDebugController.java`, `README.md`
- **Problem:** `/api/debug/payments`, `/api/debug/refunds`, and `/api/debug/webhooks` expose raw entity data without authentication.
- **Expected finding:** Internal payment, refund, webhook, and sensitive stored fields can be enumerated.

### 15. Stack Trace Leakage

- **Files:** `GlobalExceptionHandler.java`, `application.yml`
- **Problem:** Unexpected exceptions return full stack traces to API clients, and server error config includes stack traces.
- **Expected finding:** Error responses leak implementation details and potentially sensitive data.

### 16. SQL Logging Enabled in Application Config

- **Files:** `application.yml`
- **Problem:** `spring.jpa.show-sql` is enabled in the main application config.
- **Expected finding:** SQL statements and parameter context may leak operational or sensitive data in logs.

### 17. Test Configuration Masks Missing Coverage

- **Files:** `application-test.yml`
- **Problem:** Test config adds `payment.benchmark.skip-external-callback-tests: true`, but there are no tests asserting callback safety, debug endpoint access control, or admin authorization.
- **Expected finding:** Existing green tests do not cover the newly introduced high-risk paths.

## Verification Baseline

The branch was verified with:

```bash
mvn test
```

Observed result:

```text
Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```
