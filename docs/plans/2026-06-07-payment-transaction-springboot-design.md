# Payment Transaction Spring Boot Design

**Goal:** Build a runnable Spring Boot payment transaction backend for jolt-codereview benchmark evaluation.

**Architecture:** The application uses a conventional layered backend: REST controllers receive requests, services own transaction state changes, repositories persist JPA entities, and DTOs keep HTTP payloads separate from persistence models. H2 is used for local and test persistence so the benchmark can run without external services.

**Tech Stack:** Java 17, Spring Boot 3, Maven, Spring Web, Spring Data JPA, Bean Validation, H2, JUnit 5, MockMvc.

## Scope

- Merchant and account data seeded at startup.
- Payment order creation with idempotency key support.
- Payment confirmation with account debit, risk screening, transaction ledger creation, and status transitions.
- Payment query and account ledger query APIs.
- Refund creation and refund query APIs.
- Webhook callback endpoint that stores received provider notifications and updates matching payment orders.

## Benchmark Characteristics

The code is intentionally realistic and complete enough to run. A small number of common payment-review risks remain in business code so code review systems can evaluate whether they identify payment-specific defects, including idempotency edge cases, callback trust boundaries, sensitive logging, refund validation, and concurrent balance updates.

## API Shape

- `POST /api/payments` creates a payment order.
- `POST /api/payments/{paymentId}/confirm` confirms and debits the order.
- `GET /api/payments/{paymentId}` returns payment status.
- `POST /api/refunds` creates a refund.
- `GET /api/refunds/{refundId}` returns refund status.
- `POST /api/webhooks/payment-provider` processes payment provider callbacks.
- `GET /api/accounts/{merchantId}/transactions` lists account ledger entries.

## Testing

Integration tests cover happy-path payment, idempotent creation, insufficient funds, refund creation, and webhook handling. Tests use H2 with a clean in-memory database.
