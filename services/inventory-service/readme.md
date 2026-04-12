# Dịch vụ Tồn kho

`inventory-service` hiện được refactor theo cấu trúc DDD 4 lớp:

- `domain`: aggregate `InventoryItem`, `InventoryReservation`, `InventoryHistory` và các rule reserve/confirm/release.
- `application`: use case, command/result và mapping giữa use case với domain.
- `infrastructure`: JPA entity, Spring Data repository và adapter triển khai domain port.
- `interfaces`: REST controller, DTO HTTP và exception mapping.

Service này thuộc **Inventory Management Context**, chịu trách nhiệm giữ hàng, xác nhận trừ kho, hoàn kho an toàn và đảm bảo idempotency cho các thao tác trong Saga checkout.

## Chức năng chính

- `GET /health`: kiểm tra service hoạt động.
- `GET /api/v1/inventory/{productId}`: lấy snapshot tồn kho hiện tại.
- `POST /api/v1/inventory/reserve`: giữ hàng cho một order.
- `POST /api/v1/inventory/confirm`: xác nhận reservation sau khi thanh toán thành công.
- `POST /api/v1/inventory/release`: hoàn trả stock khi cần rollback.

## Quy tắc nghiệp vụ chính

- Stock không được âm.
- `reserve`, `confirm`, `release` đều yêu cầu header `Idempotency-Key`.
- Reservation chỉ có 3 trạng thái persisted:
  - `RESERVED`
  - `CONFIRMED`
  - `RELEASED`
- Idempotency được bảo đảm bằng:
  - `orderId` trong reservation
  - `idempotencyKey + eventType` trong `inventory_history`
- Event lịch sử dùng past tense theo tài liệu DDD:
  - `InventoryReserved`
  - `InventoryConfirmed`
  - `InventoryReleased`

## Cấu trúc dữ liệu

Service sở hữu các bảng:

- `inventory_item`
- `inventory_reservation`
- `inventory_reservation_item`
- `inventory_history`

## Chạy local

### Điều kiện tiên quyết

- Java 17
- PostgreSQL đang chạy
- Có database `inventory_db`

### Biến môi trường

- `SERVER_PORT` mặc định `8084`
- `DB_HOST` mặc định `localhost`
- `DB_PORT` mặc định `5432`
- `DB_NAME` mặc định `inventory_db`
- `DB_USERNAME` mặc định `admin`
- `DB_PASSWORD` mặc định `admin`

### Chạy bằng Maven Wrapper

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS/Linux:

```bash
./mvnw spring-boot:run
```

Service mặc định chạy tại `http://localhost:8084`.

### Build

Windows:

```powershell
.\mvnw.cmd clean package
```

macOS/Linux:

```bash
./mvnw clean package
```

### Test

Windows:

```powershell
.\mvnw.cmd test
```

macOS/Linux:

```bash
./mvnw test
```

## Docker

Service đã có `Dockerfile` riêng. Trong `docker-compose.yml`, service được map ra host port `8084`.

Chạy riêng database và inventory-service:

```bash
docker compose up --build db inventory-service
```

## Ghi chú triển khai

- `spring.jpa.hibernate.ddl-auto=create` đang được dùng cho môi trường dev hiện tại.
- HTTP status cho reserve khi thiếu hàng là `409 Conflict`.
- `GET /health` trả JSON `{"status":"ok"}` theo chuẩn tài liệu chung.
