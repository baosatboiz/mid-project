# Identity Service

Identity & Access bounded context for authentication and profile APIs.

## Responsibilities

- Register new users with unique username/email
- Login with JWT access + refresh token response
- Logout by blacklisting token JTI in Redis
- Return authenticated user profile

## Runtime

- Internal host: http://identity-service:8081
- Local direct port: http://localhost:8081
- Through gateway: http://localhost:8080

## API Contract

OpenAPI source of truth:
- ../../docs/api-specs/identity-service.yaml

Public endpoints:
- POST /api/v1/auth/register
- POST /api/v1/auth/login

Protected endpoints:
- POST /api/v1/auth/logout
- GET /api/v1/users/my-info

Health endpoint:
- GET /health -> {"status":"ok"}

## Layered Structure

The service follows 4-layer DDD structure by package:
- interfaces: REST controllers and exception handler
- application: use-case service, DTOs, application mappers, app exceptions
- domain: domain model and repository contracts
- infrastructure: security and persistence adapters
