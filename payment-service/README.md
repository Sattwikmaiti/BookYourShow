# Payment Service (Mock)

- **Port:** 8085
- **Role:** Dummy payment; idempotent by `lockId`, prevents double payment.

## Idempotency and double payment

- **Idempotency key:** `lockId` (one payment per lock).
- First `POST /api/payments/pay` with a `lockId`: creates payment, returns `paymentId`, `status: PAID`.
- Second request with the **same** `lockId`: returns the **same** payment (200 OK, `idempotent: true`). **No second charge.**

## API

- `POST /api/payments/pay`  
  Body: `{ "lockId": "<from lock response>", "amount": 500, "currency": "INR" }`  
  Response: `{ "paymentId", "lockId", "amount", "currency", "status": "PAID", "idempotent": false|true }`

## Run

```bash
cd payment-service && mvn spring-boot:run
```
