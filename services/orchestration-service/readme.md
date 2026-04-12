# Dịch vụ Điều phối Camunda

`orchestration-service` là service điều phối Saga bằng Camunda 7. Service này nhúng process engine, REST API của Camunda, webapp quản trị và các endpoint nội bộ để khởi động/correlate tiến trình checkout.

## Chức năng chính

- `GET /health`: Kiểm tra service đang hoạt động.
- `POST /internal/v1/checkout/start`: Khởi động process `checkout_orchestration` theo `orderId`.
- `POST /internal/v1/checkout/payment-result`: Correlate kết quả thanh toán vào process đang chờ message.
- `GET /engine-rest/**`: REST API do Camunda cung cấp sẵn.
- `GET /camunda`: Webapp Camunda để theo dõi process instance và task.

## Công nghệ

- Java 17
- Spring Boot 3.5.5
- Camunda 7.24
- PostgreSQL
- Maven Wrapper

## Chạy local

### Điều kiện tiên quyết

- Java 17
- PostgreSQL đang chạy
- Tạo database `camunda_db` nếu dùng cấu hình mặc định

### Biến môi trường

Service hiện đọc các biến sau:

- `DB_HOST` (mặc định: `localhost`)
- `DB_PORT` (mặc định: `5432`)
- `DB_NAME` (mặc định: `camunda_db`)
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

Service mặc định chạy tại `http://localhost:8086`.

### Kiểm tra nhanh

- Health check: `GET http://localhost:8086/health`
- Camunda REST: `GET http://localhost:8086/engine-rest/version`
- Camunda Webapp: `http://localhost:8086/camunda`

Tài khoản quản trị dev hiện tại:

- Username: `demo`
- Password: `demo`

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

## Ghi chú triển khai

- BPMN `checkout_orchestration` được deploy từ classpath tại `src/main/resources/processes/checkout-orchestration.bpmn`.
- Các topic external task hiện được model sẵn trong BPMN để `workflow-worker` subscribe ở bước tiếp theo.
- Tài liệu OpenAPI của service chỉ mô tả các endpoint tự viết (`/health`, `/internal/v1/checkout/**`). Bộ endpoint chuẩn của Camunda dưới `/engine-rest` không được liệt kê đầy đủ trong spec riêng của repo.
