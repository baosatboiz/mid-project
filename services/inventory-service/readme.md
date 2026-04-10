# Dịch vụ Tồn kho

Dịch vụ Tồn kho quản lý số lượng tồn theo `productId` và xử lý các bước `reserve`, `confirm`, `release` trong luồng Saga.

## Chức năng chính

- `GET /health`: Kiểm tra service đang hoạt động.
- `GET /api/v1/inventory/{productId}`: Lấy snapshot tồn kho của một sản phẩm.
- `POST /api/v1/inventory/reserve`: Giữ chỗ tồn kho cho một order.
- `POST /api/v1/inventory/confirm`: Xác nhận reservation sau khi thanh toán thành công.
- `POST /api/v1/inventory/release`: Trả lại tồn kho khi cần rollback hoặc compensation.

Lưu ý: ba endpoint Saga bắt buộc gửi header `Idempotency-Key`.

## Công nghệ

- Java 17
- Spring Boot 3.4.3
- Spring Data JPA
- PostgreSQL
- Maven Wrapper

## Chạy local

### Điều kiện tiên quyết

- Java 17
- PostgreSQL đang chạy
- Tạo database `inventory_db` nếu bạn muốn dùng giá trị mặc định của service

### Biến môi trường

Service đọc các biến sau:

- `DB_HOST` (mặc định: `localhost`)
- `DB_PORT` (mặc định: `5432`)
- `DB_NAME` (mặc định: `inventory_db`)
- `DB_USERNAME` (mặc định: `admin`)
- `DB_PASSWORD` (mặc định: `admin`)

### Chạy bằng Maven Wrapper

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS/Linux:

```bash
./mvnw spring-boot:run
```

Service mặc định chạy ở `http://localhost:8082`.

### Build jar

Windows:

```powershell
.\mvnw.cmd clean package
```

macOS/Linux:

```bash
./mvnw clean package
```

### Chạy test

Windows:

```powershell
.\mvnw.cmd test
```

macOS/Linux:

```bash
./mvnw test
```

## Chạy bằng Docker Compose

Repo đã có `Dockerfile` riêng cho `inventory-service` và entry trong `docker-compose.yml`. Để chạy riêng database và inventory service:

```bash
docker compose up --build db inventory-service
```

## Ghi chú cấu hình

- `application.properties` đang đặt `server.port=8082`.
- Service dùng `DB_USERNAME`, không dùng `DB_USER`.
- `spring.jpa.hibernate.ddl-auto=create` sẽ tạo lại schema mới khi service khởi động.
