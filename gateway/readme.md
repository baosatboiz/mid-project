# Gateway Service

## Mục đích

Gateway là điểm vào duy nhất cho client trong hệ thống microservices. Service này route request đến các service backend và kiểm tra JWT trước khi cho phép truy cập các endpoint cần xác thực.

- Host port: `8080`
- Container port: `8000`
- Health endpoint: `GET /health` -> `{"status":"ok"}`

## Công nghệ

- Java 21
- Spring Boot
- Spring Cloud Gateway
- JWT (JJWT)

## Routing hiện tại

| Incoming path | Upstream service |
|---|---|
| `/api/v1/products`, `/api/v1/products/**` | `http://product-service:8082` |
| `/api/v1/auth/**`, `/api/v1/users/**` | `http://identity-service:8081` |
| `/api/v1/payments`, `/api/v1/payments/**` | `http://payment-service:8085` |
| `/api/v1/orders`, `/api/v1/orders/**` | `http://order-service:8083` |
| `/api/v1/inventory`, `/api/v1/inventory/**` | `http://inventory-service:8084` |

Lưu ý: upstream URL dùng tên service trong Docker Compose DNS, không dùng localhost.

## Xác thực và bảo mật

Gateway sử dụng `GatewayJwtAuthFilter` để enforce JWT.

### Public paths (không cần token)

- `/health`
- `/api/v1/auth/register`
- `/api/v1/auth/login`
- `/api/v1/products`
- Tất cả path bắt đầu bằng `/api/v1/products/`

### Private paths

Tất cả path còn lại bắt buộc có header `Authorization: Bearer <token>` hợp lệ.

### Header nội bộ được inject sau khi xác thực

- `X-Auth-User-Id`
- `X-Auth-User-Roles`

Gateway từ chối request nếu client cố gắng gửi sẵn 2 header trên (chống spoofing).

## Biến môi trường

Gateway đọc cấu hình từ environment variables:

| Variable | Default |
|---|---|
| `SERVER_PORT` | `8000` |
| `PRODUCT_SERVICE_URL` | `http://product-service:8082` |
| `IDENTITY_SERVICE_URL` | `http://identity-service:8081` |
| `PAYMENT_SERVICE_URL` | `http://payment-service:8085` |
| `ORDER_SERVICE_URL` | `http://order-service:8083` |
| `INVENTORY_SERVICE_URL` | `http://inventory-service:8084` |
| `JWT_SECRET` | `dev-placeholder-change-me` |

Khuyến nghị production: set `JWT_SECRET` bằng giá trị mạnh và quản lý qua secret manager.

## Chạy service

### Cách 1: chạy bằng Docker Compose (khuyên dùng)

```bash
docker compose up -d --build gateway
```

### Cách 2: chạy local trong thư mục gateway

```bash
./mvnw spring-boot:run
```

## Kiểm tra nhanh

```bash
# Health check
curl http://localhost:8080/health

# Public route (không token)
curl "http://localhost:8080/api/v1/products"

# Private route (cần token)
curl -H "Authorization: Bearer <token>" \
	"http://localhost:8080/api/v1/orders"
```

Kết quả kỳ vọng:

- `/health` trả `200` và body `{"status":"ok"}`
- Route private không token trả `401`
- Token sai hoặc hết hạn trả `401`

## Thư mục liên quan

- `src/main/resources/application.yaml`: routes + upstream URLs
- `src/main/java/com/example/gateway/config/GatewayJwtAuthFilter.java`: JWT filter
- `src/main/java/com/example/gateway/controller/HealthController.java`: endpoint health
