# Product Service

Service thuộc ngữ cảnh Catalog, phục vụ các API truy vấn sản phẩm.

## Phạm vi
- Bounded context: Catalog
- Dữ liệu sở hữu: products, categories
- Nguồn hợp đồng API: ../../docs/api-specs/product-service.yaml

## Endpoint
- GET /health
- GET /api/v1/products
- GET /api/v1/products/{productId}

Tất cả phản hồi nghiệp vụ sử dụng cấu trúc `ApiResponse { code, message, result }`.

## Kiến trúc nội bộ (hiện tại)
- Interfaces: `interfaces/rest`, `interfaces/rest/dto`, `interfaces/rest/error`
- Application: `application/catalog/usecase`, `application/catalog/service`, `application/common`
- Domain: `domain/catalog/model`, `domain/catalog/valueobject`, `domain/catalog/port`
- Infrastructure: `infrastructure/catalog/persistence`, `infrastructure/persistence/jpa/entity`, `infrastructure/persistence/jpa/repository`

## Môi trường chạy
- Java 21
- Spring Boot 4.x
- PostgreSQL + Flyway
- Cổng mặc định: 8082
- Compose DNS: product-service

## Ghi chú
- Service hiện đang được triển khai theo hướng chỉ đọc (read-only) cho luồng truy vấn sản phẩm, phù hợp với giai đoạn DDD/kiến trúc hiện tại.
- Giao tiếp giữa các service trong môi trường container phải dùng tên service Docker (không dùng localhost).
