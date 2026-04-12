# Identity Service

Bounded context Identity & Access cho các API xác thực và thông tin hồ sơ người dùng.

## Trách nhiệm

- Đăng ký người dùng mới với username/email duy nhất
- Đăng nhập và trả về JWT access token + refresh token
- Đăng xuất bằng cách đưa token JTI vào blacklist trong Redis
- Trả về thông tin hồ sơ của người dùng đã xác thực

## Môi trường chạy

- Internal host: http://identity-service:8081
- Local direct port: http://localhost:8081
- Through gateway: http://localhost:8080

## Hợp đồng API

Nguồn OpenAPI chuẩn:
- ../../docs/api-specs/identity-service.yaml

Endpoint public:
- POST /api/v1/auth/register
- POST /api/v1/auth/login

Endpoint cần xác thực:
- POST /api/v1/auth/logout
- GET /api/v1/users/my-info

Endpoint health:
- GET /health -> {"status":"ok"}

## Cấu trúc phân lớp

Service tuân theo cấu trúc DDD 4 lớp theo package:
- interfaces: REST controller và exception handler
- application: use-case service, DTO, application mapper, app exception
- domain: domain model và repository contract
- infrastructure: security và persistence adapter
