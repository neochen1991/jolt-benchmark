# Payment Transaction Service

Spring Boot payment transaction backend for jolt-codereview benchmark evaluation.

## Features

- Create, confirm, and query payment orders.
- Idempotent payment and refund request handling.
- Merchant account balance and transaction ledger persistence.
- Refund creation and lookup.
- Payment provider webhook ingestion.
- Demo H2 database seed data for `merchant-demo` and `merchant-small`.
- Integration tests for core payment flows.

## Run

```bash
mvn spring-boot:run
```

The service starts on `http://localhost:8080`.

## Test

```bash
mvn test
```

## Main APIs

- `POST /api/payments`
- `POST /api/payments/{paymentId}/confirm`
- `GET /api/payments/{paymentId}`
- `POST /api/refunds`
- `GET /api/refunds/{refundId}`
- `POST /api/webhooks/payment-provider`
- `GET /api/accounts/{merchantId}/transactions`
- `GET /api/rare-issues/payments/{paymentId}/audit`
- `POST /api/rare-issues/merchants/{merchantId}/bulk-adjust`
- `GET /api/rare-issues/debug`
- `GET /api/rare-issues/errors`

## Example Payment Request

```json
{
  "merchantId": "merchant-demo",
  "customerId": "customer-1001",
  "amount": 128.50,
  "currency": "CNY",
  "paymentMethod": "WALLET",
  "clientOrderNo": "client-order-1001",
  "idempotencyKey": "pay-idem-1001",
  "description": "course package"
}
```

## Benchmark Notes

The application is intentionally realistic and runnable. It also preserves a few payment-domain review targets in business code so a code review evaluator can inspect idempotency, webhook trust, sensitive logging, refund validation, and balance update behavior in context.
