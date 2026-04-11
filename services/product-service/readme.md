# Product Service

Catalog context service for product query APIs.

## Scope
- Bounded context: Catalog
- Owned data: products, categories
- Contract source: ../../docs/api-specs/product-service.yaml

## Endpoints
- GET /health
- GET /api/v1/products
- GET /api/v1/products/{productId}

All business responses use `ApiResponse { code, message, result }`.

## Internal Architecture (Current)
- Interfaces: `interfaces/rest`, `interfaces/rest/dto`, `interfaces/rest/error`
- Application: `application/catalog/usecase`, `application/catalog/service`, `application/common`
- Domain: `domain/catalog/model`, `domain/catalog/valueobject`, `domain/catalog/port`
- Infrastructure: `infrastructure/catalog/persistence`, `infrastructure/persistence/jpa/entity`, `infrastructure/persistence/jpa/repository`

## Runtime
- Java 21
- Spring Boot 4.x
- PostgreSQL + Flyway
- Default port: 8082
- Compose DNS: product-service

## Notes
- This service is currently implemented as read-only for product query flow to match the active DDD/architecture phase.
- Inter-service communication must use Docker service names (not localhost) in container runtime.
