# Dịch vụ Thanh toán (Payment Service)

`payment-service` hiện được cấu trúc theo mô hình DDD 4 lớp:

- `domain`: aggregate root `Payment`, domain event `PaymentEvent`, value object/enum `PaymentStatus`, cùng các exception và repository interface (port).
- `application`: định nghĩa use case, command, kết quả trả về và `PaymentCorrelator` port để giao tiếp với Workflow Engine.
- `infrastructure`: cấu hình (config), JPA entity, mapper dữ liệu bền vững, adapter repository, và adapter HTTP (`HttpPaymentCorrelator`).
- `interfaces`: REST API controllers, DTO form, mapper DTO và cơ chế xử lý ngoại lệ (Exception Handler) chung.

Service này vận hành trong không gian **Payment Management Context**, chịu trách nhiệm quản lý thông tin giao dịch, theo dõi trạng thái tiến độ thanh toán và liên kết (correlate) kết quả về `orchestration-service` để điều phối quy trình Checkout Saga tương ứng (Confirm hoặc Release hàng hoá).

## Chức năng chính

- `POST /api/v1/payments/initiate`: khởi tạo thanh toán mới cho đơn hàng (được khởi gán trạng thái `PENDING`).
- `POST /api/v1/payments/mock-result`: giả lập endpoint webhook nhận kết quả phản hồi từ Cổng thanh toán (Gateway) và tự động correlate lên Saga.
- `GET /api/v1/payments/{paymentId}`: lấy tra cứu trực tiếp thông tin trạng thái một hóa đơn giao dịch.
- `GET /health`: endpoint tiện ích kiểm tra tình trạng sẵn sàng của service.

## Quy tắc nghiệp vụ chính

- Giao dịch có luồng trạng thái cụ thể: Từ `PENDING` thành `SUCCEEDED` hoặc từ `PENDING` thành `FAILED`.
- Các trạng thái đã hoàn tất thanh toán (`SUCCEEDED` / `FAILED`) không cho phép transition sang bất kỳ trạng thái nào khác.
- Yêu cầu correlate tới Camunda (Tích hợp Saga) **bắt buộc chạy sau** khi cơ sở dữ liệu xác nhận commit lưu trữ thành công trạng thái giao dịch mới.
- Trong quá trình correlate kết quả trong Saga, `orderId` đóng vai trò là `businessKey` định danh dòng chảy quy trình phía Workflow Worker.
- Mỗi đơn hàng (gắn với `orderId` tương ứng) chỉ được phép tạo 1 thanh toán duy nhất (`UNIQUE` constraint).

## Cấu trúc dữ liệu

Service độc lập quản lý kho lưu dữ liệu tại DB `payment_db`:

- `payments` (Lưu thông tin giao dịch chính)
- `payment_events` (Nhật ký chuỗi sự kiện được phát ra)

## Chạy local

### Điều kiện tiên quyết

- Java 17 hoặc 21
- PostgreSQL sẵn sàng kết nối được
- Đã tồn tại sẵn database `payment_db`

### Biến môi trường hệ thống

- `SERVER_PORT` mặc định mang giá trị `8085`
- `DB_HOST` mặc định mang giá trị `localhost`
- `DB_PORT` mặc định mang giá trị `5432`
- `DB_NAME` mặc định mang giá trị `payment_db`
- `DB_USERNAME` mặc định mang giá trị `admin`
- `DB_PASSWORD` mặc định mang giá trị `admin`
- `ORCHESTRATION_SERVICE_URL` mặc định trỏ về `http://orchestration-service:8086`

### Chạy bằng Maven Wrapper

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS/Linux:

```bash
./mvnw spring-boot:run
```

Service mặc định lắng nghe ở phân luồng `http://localhost:8085`.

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

Service đã được đăng ký bằng `Dockerfile` nội bộ và khai báo tại kiến trúc `docker-compose.yml`. Node được publish public cho máy chủ host thụ lý cổng `8085`.

Start service và dependency đi kèm:

```bash
docker compose up --build db payment-service
```

## Ghi chú triển khai

- Config persistence cho dự án backend đang thiết lập tham số `spring.jpa.hibernate.ddl-auto=update`.
- Lỗi nghiệp vụ nội bộ `ApplicationError.CORRELATION_FAILED` (khi Camunda lỗi/kết nối hỏng) sẽ sinh ra HTTP code 500 (mã nội bộ: `5000`).
- Nếu thanh toán thiếu/lỗi các parameter, API lập tức từ chối request với mã lỗi 400 (`MISSING_REQUIRED_FIELD`).
