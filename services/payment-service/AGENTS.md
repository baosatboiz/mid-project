# AGENTS.md — Payment Service (Payment Management Context)

> Tài liệu này bổ sung cho `.ai/AGENTS.md` (project-wide rules). Đọc file đó trước, rồi đọc file này.

---

## Phạm vi Bounded Context

**Payment Management Context** — sở hữu dữ liệu: `payments`, `payment_events`.

- Không truy cập bảng của bất kỳ service nào khác.
- Giao tiếp với Orchestration Service qua Camunda REST API (`/engine-rest/message`).
- Port mặc định: **8085**.

---

## Domain Model

### Payment Aggregate Root (`Payment.java`)

| Trường | Kiểu | Mô tả |
|---|---|---|
| `paymentId` | String (UUID) | Khóa chính |
| `orderId` | String | Business key của Saga (unique) |
| `amount` | BigDecimal | Số tiền cần thanh toán |
| `paymentMethod` | String | Phương thức (COD, CREDIT_CARD, ...) |
| `status` | PaymentStatus | PENDING / SUCCEEDED / FAILED |
| `transactionId` | String (nullable) | Mã giao dịch bên ngoài khi thành công |
| `failureReason` | String (nullable) | Lý do thất bại |

### PaymentStatus

```
PENDING → SUCCEEDED (markSucceeded)
PENDING → FAILED    (markFailed)
```
Không được phép transition từ SUCCEEDED/FAILED.

### Domain Events (PaymentEvent records)

| Event Type | Khi nào |
|---|---|
| `PaymentInitiated` | Payment mới được tạo |
| `PaymentSucceeded` | Callback thành công |
| `PaymentFailed` | Callback thất bại |

---

## API Contract

Xem đầy đủ tại [`docs/api-specs/payment-service.yaml`](../../docs/api-specs/payment-service.yaml).

| Endpoint | Method | Response | Mô tả |
|---|---|---|---|
| `/api/v1/payments/initiate` | POST | 201 | Khởi tạo payment (PENDING) |
| `/api/v1/payments/mock-result` | POST | 200 | Giả lập callback + correlate Saga |
| `/api/v1/payments/{paymentId}` | GET | 200 | Tra cứu giao dịch |
| `/health` | GET | 200 | Health check |

---

## Luồng Saga

```mermaid
sequenceDiagram
    participant W as Workflow Worker
    participant P as Payment Service
    participant C as Camunda

    W->>P: POST /api/v1/payments/initiate {orderId, amount, paymentMethod}
    P-->>W: 201 {paymentId, status=PENDING}

    Note over C,P: Trạng thái chờ Payment Callback

    W->>P: POST /api/v1/payments/mock-result {paymentId, status=SUCCEEDED/FAILED}
    P->>P: markSucceeded() / markFailed()
    P->>C: POST /engine-rest/message {messageName=payment-message, businessKey=orderId}
    P-->>W: 200 {updatedPayment}
```

---

## Mã lỗi nội bộ

| Code | ApplicationError | HTTP |
|---|---|---|
| 7001 | PAYMENT_NOT_FOUND | 404 |
| 7002 | MISSING_REQUIRED_FIELD | 400 |
| 7003 | INVALID_PAYMENT_STATE | 409 |
| 5000 | CORRELATION_FAILED | 500 |

---

## Database

- **Tên DB**: `payment_db` (riêng biệt — Database per Service)
- **Bảng**: `payments`, `payment_events`
- JPA DDL: `spring.jpa.hibernate.ddl-auto=update`

---

## Khi làm việc trong service này

1. Không thêm dependency vào domain layer (giữ pure POJO).
2. Mọi thay đổi trạng thái chỉ qua method của `Payment` aggregate.
3. Correlation về Camunda **phải xảy ra sau khi lưu DB thành công**.
4. Nếu correlation thất bại → ném `ApplicationError.CORRELATION_FAILED` → trả 5000.
5. Mỗi lần thêm endpoint: cập nhật `docs/api-specs/payment-service.yaml` và `readme.md`.
