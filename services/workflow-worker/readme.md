# Dịch vụ Workflow Worker

`workflow-worker` là worker poll external task từ Camunda engine và gọi các service downstream như `inventory-service`, `order-service`, `payment-service` để thực thi các bước của Saga checkout.

## Chức năng chính

- `GET /health`: Kiểm tra service đang hoạt động.
- Poll Camunda External Task Client tại `http://orchestration-service:8086/engine-rest` hoặc URL được cấu hình qua biến môi trường.
- Subscribe các topic:
  - `reserve-inventory`
  - `update-order-stock-reserved`
  - `initiate-payment`
  - `update-order-paid`
  - `confirm-inventory`
  - `update-order-confirmed`
  - `release-inventory`
  - `update-order-cancelled-inventory`
  - `update-order-cancelled-payment`

## Công nghệ

- Java 17
- Spring Boot 3.5.5
- Camunda External Task Client 7.24
- Spring Web
- Maven Wrapper

## Chạy local

### Điều kiện tiên quyết

- Java 17
- `orchestration-service` đang chạy và truy cập được
- `order-service`, `inventory-service` và `payment-service` truy cập được nếu muốn worker xử lý task thật

### Biến môi trường

Service đọc các biến sau:

- `CAMUNDA_BASE_URL` (mặc định: `http://orchestration-service:8086/engine-rest`)
- `WORKER_ID` (mặc định: `workflow-worker`)
- `ORDER_SERVICE_BASE_URL` (mặc định: `http://order-service:8083`)
- `INVENTORY_SERVICE_BASE_URL` (mặc định: `http://inventory-service:8082`)
- `PAYMENT_SERVICE_BASE_URL` (mặc định: `http://payment-service:8085`)

Ngoài ra service còn có cấu hình timeout và retry trong `application.properties`:

- `workflow-worker.max-tasks`
- `workflow-worker.lock-duration-ms`
- `workflow-worker.async-response-timeout-ms`
- `workflow-worker.initial-retries`
- `workflow-worker.retry-timeout-ms`
- `workflow-worker.connect-timeout`
- `workflow-worker.read-timeout`

### Chạy bằng Maven Wrapper

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS/Linux:

```bash
./mvnw spring-boot:run
```

Service mặc định chạy tại `http://localhost:8087`.

### Kiểm tra nhanh

- Health check: `GET http://localhost:8087/health`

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

- Service này không có business API public ngoài `GET /health`.
- Worker hiện dùng service name trong cấu hình mặc định để phù hợp môi trường Docker Compose.
- Topic `reserve-inventory` đang map lỗi nghiệp vụ inventory sang BPMN error `INVENTORY_RESERVE_FAILED`.
- `initiate-payment` đang bám contract dự kiến của `payment-service`, nên cần đồng bộ khi `payment-service` được triển khai thật.
