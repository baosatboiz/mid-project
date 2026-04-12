# Payment Service

## Overview

Payment Service quan ly vong doi thanh toan trong checkout saga:
- khoi tao payment voi trang thai `PENDING`
- nhan mock callback de chuyen sang `SUCCEEDED` hoac `FAILED`
- luu payment events de phuc vu trace trang thai

## Endpoints

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/v1/payments/initiate` | Tao payment moi cho mot order |
| `POST` | `/api/v1/payments/mock-result` | Gia lap callback ket qua thanh toan |
| `GET` | `/api/v1/payments/{paymentId}` | Lay chi tiet payment |
| `GET` | `/health` | Health check |

## Running

```bash
docker compose up payment-service --build
```

## Notes

- Service dung PostgreSQL va Flyway migration.
- Gateway route nen tro `/api/v1/payments/**` toi `payment-service`.
- `mock-result` duoc thiet ke idempotent cho payment da xu ly ket qua.
