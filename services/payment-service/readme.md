# Payment Service

Payment Service thuộc **Payment Management Context** trong kiến trúc DDD.
Chịu trách nhiệm quản lý payment record, theo dõi trạng thái và correlate kết quả về orchestration-service để tiếp tục hoặc bồi hoàn Checkout Saga.

---

## Cấu trúc DDD

Service được tổ chức theo 4 tầng DDD trong `src/main/java`:

```
com.example.paymentservice/
├── domain/                          ← Nghiệp vụ thuần (không phụ thuộc framework)
│   ├── model/
│   │   ├── Payment.java             ← Aggregate Root
│   │   ├── PaymentEvent.java        ← Domain Event (record)
│   │   └── PaymentStatus.java       ← Enum: PENDING, SUCCEEDED, FAILED
│   ├── exception/
│   │   └── InvalidPaymentStateException.java
│   └── repository/
│       └── PaymentRepository.java   ← Port (interface)
│
├── application/                     ← Use case điều phối domain objects
│   ├── command/
│   │   ├── InitiatePaymentCommand.java
│   │   └── MockPaymentResultCommand.java
│   ├── exception/
│   │   ├── ApplicationError.java
│   │   └── ApplicationException.java
│   ├── mapper/
│   │   └── PaymentApplicationMapper.java
│   ├── port/
│   │   └── PaymentCorrelator.java   ← Port gửi kết quả về Camunda
│   ├── result/
│   │   ├── PaymentResult.java
│   │   └── PaymentEventResult.java
│   └── usecase/
│       ├── InitiatePaymentUseCase.java
│       ├── MockPaymentResultUseCase.java
│       └── GetPaymentUseCase.java
│
├── infrastructure/                  ← Triển khai kỹ thuật (JPA, HTTP)
│   ├── config/
│   │   └── RestTemplateConfig.java
│   ├── correlation/
│   │   └── HttpPaymentCorrelator.java  ← Gọi Camunda REST API
│   └── persistence/
│       ├── adapter/
│       │   └── PaymentRepositoryAdapter.java
│       ├── entity/
│       │   ├── PaymentJpaEntity.java
│       │   └── PaymentEventJpaEntity.java
│       ├── mapper/
│       │   └── PaymentPersistenceMapper.java
│       └── repository/
│           └── SpringDataPaymentRepository.java
│
└── interfaces/                      ← Điểm vào REST
    └── rest/
        ├── HealthController.java
        ├── PaymentController.java
        ├── dto/
        │   ├── ApiResponse.java
        │   ├── InitiatePaymentRequest.java
        │   ├── MockPaymentResultRequest.java
        │   ├── PaymentEventResponse.java
        │   └── PaymentResponse.java
        ├── exception/
        │   ├── ErrorCode.java
        │   └── GlobalExceptionHandler.java
        └── mapper/
            └── PaymentRestMapper.java
```

---

## Các endpoint

| Phương thức | Endpoint | Mã phản hồi | Mô tả |
|---|---|---|---|
| `POST` | `/api/v1/payments/initiate` | 201, 400 | Khởi tạo thanh toán (PENDING) |
| `POST` | `/api/v1/payments/mock-result` | 200, 400, 404, 409 | Giả lập callback kết quả + correlate Saga |
| `GET` | `/api/v1/payments/{paymentId}` | 200, 404 | Tra cứu giao dịch |
| `GET` | `/health` | 200 | Health check |

---

## Mô hình trạng thái Payment

```
PENDING ──(markSucceeded)──→ SUCCEEDED
PENDING ──(markFailed)─────→ FAILED
```

- `PENDING`: payment vừa được khởi tạo, đang chờ callback
- `SUCCEEDED`: payment thành công → Saga tiếp tục Confirm Inventory → Order CONFIRMED
- `FAILED`: payment thất bại → Saga tiếp tục Release Inventory → Order CANCELLED

---

## Domain Events

| Event | Trigger |
|---|---|
| `PaymentInitiated` | `POST /initiate` tạo payment mới |
| `PaymentSucceeded` | `POST /mock-result` với status=SUCCEEDED |
| `PaymentFailed` | `POST /mock-result` với status=FAILED |

---

## Luồng Checkout Saga

```
Workflow Worker → POST /api/v1/payments/initiate
                → Payment(PENDING) lưu DB
                → Trả 201 Created

Gateway/Client  → POST /api/v1/payments/mock-result
                → Cập nhật Payment(SUCCEEDED/FAILED)
                → Correlate kết quả về orchestration-service

Camunda nhận message:
  paymentSuccess=true  → Confirm Inventory → Order CONFIRMED
  paymentSuccess=false → Release Inventory → Order CANCELLED
```

---

## Mã lỗi nội bộ

| Mã | Ý nghĩa | HTTP Status |
|---|---|---|
| 1000 | Thành công | 200/201 |
| 7001 | Payment không tồn tại | 404 |
| 7002 | Dữ liệu thanh toán không hợp lệ | 400 |
| 7003 | Conflict trạng thái thanh toán | 409 |
| 5000 | Lỗi hệ thống nội bộ | 500 |

---

## Yêu cầu chạy local

- Java 17
- Maven 3.8+ hoặc Maven Wrapper
- PostgreSQL

---

## Biến môi trường

| Biến | Mô tả | Mặc định |
|---|---|---|
| `DB_HOST` | PostgreSQL host | `localhost` |
| `DB_PORT` | PostgreSQL port | `5432` |
| `DB_NAME` | Tên database | `payment_db` |
| `DB_USERNAME` | Username DB | `admin` |
| `DB_PASSWORD` | Password DB | `admin` |
| `ORCHESTRATION_SERVICE_URL` | Base URL của orchestration-service | `http://orchestration-service:8086` |

> **Lưu ý**: Payment service sở hữu database riêng (`payment_db`) — không chia sẻ với bất kỳ service nào khác (Database per Service pattern).

---

## Chạy local

Từ thư mục `services/payment-service`:

```powershell
.\mvnw.cmd spring-boot:run
```

Hoặc:

```bash
./mvnw spring-boot:run
```

Service chạy mặc định ở port `8085`.

---

## Build và test

Build:

```bash
./mvnw clean package
```

Test:

```bash
./mvnw test
```

---

## Ghi chú triển khai

- `POST /api/v1/payments/mock-result` sẽ trả 409 nếu orchestration chưa có process đang chờ payment; các lỗi hệ thống khác vẫn trả 5000.
- Payment và Camunda process instance được liên kết qua `orderId` (business key).
- Table `payments` có ràng buộc `UNIQUE(orderId)` — mỗi order chỉ có một payment active.
