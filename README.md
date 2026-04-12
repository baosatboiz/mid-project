# Ecommerce Microservices

[![Stars](https://img.shields.io/github/stars/hungdn1701/microservices-assignment-starter?style=social)](https://github.com/hungdn1701/microservices-assignment-starter/stargazers)
[![Forks](https://img.shields.io/github/forks/hungdn1701/microservices-assignment-starter?style=social)](https://github.com/hungdn1701/microservices-assignment-starter/network/members)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

> Hệ thống thương mại điện tử dựa trên kiến trúc Microservices và Domain-Driven Design (DDD), ứng dụng Camunda để điều phối luồng Saga Checkout.

> **New to this repo?** See [`GETTING_STARTED.md`](GETTING_STARTED.md) for setup instructions and workflow guide.

---

## Team Members

| Họ và tên        | Mã sinh viên | Vai trò | Đóng góp                                                |
|------------------|--------------|---------|---------------------------------------------------------|
| Phan Văn Bang    | B22DCCN057   | Member  | Order Service, Inventory Service, Orchestration Service |
| Trần Đào Gia Bảo | B22DCCN069   | Leader  | Identity Service, Product Service, Api-Gateway          |
| Trần Trung Dũng  | B22DCCN141   | Member  | Payment Service, Frontend                               |

docker compose up -d --build

---

## Business Process

- **Domain**: Thương mại điện tử
- **Business Process**: Đăng ký và xác thực tài khoản người dùng, truy vấn product catalog công khai (read-only) và điều phối luồng đặt hàng - thanh toán (order-payment orchestration).
- **Các actor**: Guest user, Registered user, Workflow worker, Camunda engine.
- **Phạm vi**:
  - Quản lý tài khoản: Đăng ký người dùng, đăng nhập/đăng xuất (quản lý JWT), xem thông tin profile.
  - Quản lý danh mục: Truy vấn danh sách và chi tiết sản phẩm.
  - Đặt hàng & Thanh toán (Saga Orchestration): Khởi tạo đơn hàng → Giữ chỗ kho (Reserve Inventory) → Khởi tạo thanh toán (Initiate Payment) → Cập nhật đơn hàng (Waiting) → Nhận kết quả thanh toán → Xác nhận/Giải phóng kho → Chuyển trạng thái hóa đơn (Confirmed/Cancelled).

---

## Architecture

```mermaid
flowchart TD
    G[Guest User] --> R[Đăng ký]
    R --> U[Registered User]

    subgraph IAM[Identity & Access Context]
        R
        LG[Đăng nhập<br/>phát hành JWT]
        LO[Đăng xuất<br/>blacklist token]
    end

    U --> LG
    U --> LO

    subgraph CAT[Catalog Context]
        BR[Duyệt product catalog]
    end

    LG --> BR

    BR --> CO[Tạo order]

    subgraph CHECKOUT[Checkout Saga Context]
        SP[Start Saga]
        RS[Reserve Inventory]
        PI[Initiate Payment]
        US_W[Update Order: WAITING_PAYMENT]
        PS[Correlate Payment Result]
        GW{Payment OK?}
        CF[Confirm Inventory]
        RL[Release Inventory]
        US_C[Update Order Status]
    end

    CO --> SP --> RS --> PI --> US_W --> PS --> GW
    GW -->|Có| CF --> US_C
    GW -->|Không / Timeout| RL --> US_C
``` 

| Component                 | Responsibility                                   | Tech Stack                      | Port |
|---------------------------|--------------------------------------------------|---------------------------------|------|
| **Frontend**              | Ứng dụng giao diện khách hàng                    | React/Next.js/Vue (N/A)         | 3000 |
| **Gateway**               | API Gateway, Route requests                      | Spring Cloud Gateway            | 8080 |
| **Identity Service**      | Auth, quản lý user, cấp JWT, logout (blacklist)  | Spring Boot, PostgreSQL, Redis  | 8081 |
| **Product Service**       | Quản lý kho sản phẩm (read-only từ user)         | Spring Boot, PostgreSQL         | 8082 |
| **Order Service**         | Quản lý đơn hàng, theo dõi workflow checkout     | Spring Boot (DDD), PostgreSQL   | 8083 |
| **Inventory Service**     | Giữ chỗ (Reserve), Confirm/Release kho           | Spring Boot (DDD), PostgreSQL   | 8084 |
| **Payment Service**       | Xử lý thanh toán webhook, cung cấp payment state | Spring Boot (DDD), PostgreSQL   | 8085 |
| **Orchestration Service** | Điều khiển Camunda BPM Saga flow                 | Spring Boot, Camunda, Postgres  | 8086 |

> Full documentation: [`docs/architecture.md`](docs/architecture.md) · [`docs/analysis-and-design.md`](docs/analysis-and-design.md)

---

## Getting Started

```bash
# Clone and initialize
git clone <your-repo-url>
cd <project-folder>
cp .env.example .env

# Build and run
docker compose up --build
```

### Verify

```bash
curl http://localhost:8080/actuator/health   # Gateway
curl http://localhost:8081/actuator/health   # Identity Service
curl http://localhost:8082/actuator/health   # Product Service
curl http://localhost:8083/actuator/health   # Order Service
curl http://localhost:8084/actuator/health   # Inventory Service
curl http://localhost:8085/actuator/health   # Payment Service
curl http://localhost:8086/actuator/health   # Orchestration Service

```

---

## API Documentation

- [Identity Service — OpenAPI Spec](docs/api-specs/identity-service.yaml)
- [Inventory Service — OpenAPI Spec](docs/api-specs/inventory-service.yaml)
- [Order Service — OpenAPI Spec](docs/api-specs/order-service.yaml)
- [Payment Service — OpenAPI Spec](docs/api-specs/payment-service.yaml)
- [Product Service — OpenAPI Spec](docs/api-specs/product-service.yaml)
---

## License

This project uses the [MIT License](LICENSE).

> Template by [Hung Dang](https://github.com/hungdn1701) · [Template guide](GETTING_STARTED.md)

