# Order Service

Order Service hiện được tổ chức theo 4 layer DDD trong `src/main/java`:

- `domain`: aggregate `Order`, `OrderItem`, `OrderEvent`, `OrderStatus`, repository port
- `application`: use case, command, result, mapper và orchestration port
- `infrastructure`: JPA entity/repository/adapter và HTTP adapter gọi `orchestration-service`
- `interfaces`: REST controller, DTO HTTP, mapper và exception handler

## Chức năng hiện tại

- `POST /api/v1/orders`: tạo order, persist trạng thái `PENDING`, start Saga và trả `202 Accepted`
- `PATCH /api/v1/orders/{id}/status`: cập nhật trạng thái theo state machine DDD
- `POST /api/v1/orders/{id}/compensation`: chuyển order sang `CANCELLED`
- `GET /api/v1/orders/{id}`: lấy chi tiết order
- `GET /api/v1/orders/user/{userId}`: lấy danh sách order theo user
- `GET /health`: health check

## State model

Trạng thái persisted của order:

- `PENDING`
- `WAITING_PAYMENT`
- `CONFIRMED`
- `CANCELLED`

State transition hợp lệ:

- `PENDING -> WAITING_PAYMENT`
- `PENDING -> CANCELLED`
- `WAITING_PAYMENT -> CONFIRMED`
- `WAITING_PAYMENT -> CANCELLED`

## Domain events hiện tại

- `OrderCreated`
- `CheckoutSagaStarted`
- `OrderWaitingPayment`
- `OrderConfirmed`
- `OrderCancelled`

## Yêu cầu chạy local

- Java 17
- Maven 3.8+ hoặc Maven Wrapper
- PostgreSQL

## Biến môi trường

| Biến | Mô tả | Mặc định |
|---|---|---|
| `DB_HOST` | PostgreSQL host | `localhost` |
| `DB_PORT` | PostgreSQL port | `5432` |
| `DB_NAME` | Tên database | `order_db` |
| `DB_USERNAME` | Username DB | `admin` |
| `DB_PASSWORD` | Password DB | `admin` |
| `ORCHESTRATION_SERVICE_URL` | Base URL của orchestration-service | `http://orchestration-service:8086` |

## Chạy local

Từ thư mục `services/order-service`:

```powershell
.\mvnw.cmd spring-boot:run
```

Hoặc:

```bash
./mvnw spring-boot:run
```

Service chạy mặc định ở port `8083`.

## Build và test

Build:

```bash
./mvnw clean package
```

Test:

```bash
./mvnw test
```

## Ghi chú triển khai

- `POST /api/v1/orders` sẽ rollback transaction nếu gọi `orchestration-service` để start Saga bị lỗi.
- README này mô tả implementation hiện tại của `order-service`, không mô tả workflow-worker vì service đó không có source code trong branch này.
