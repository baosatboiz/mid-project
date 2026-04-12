# Product Service Agent Instructions

## Inheritance and Priority
This file extends project-wide rules from ../../.ai/AGENTS.md.
- If any rule here conflicts with ../../.ai/AGENTS.md, follow ../../.ai/AGENTS.md.
- Use this file only for Product Service specific constraints.

## Service Scope
This service is the Source of Truth for the Catalog bounded context.
- Owned data: Product, Category.
- Main responsibilities: product/catalog APIs and catalog data lifecycle inside this service boundary.
- Never access databases owned by other services.

## Runtime and Stack
- Language: Java 21.
- Framework: Spring Boot 4.x.
- Data layer: PostgreSQL + Flyway.
- Service DNS: product-service.
- Default port: 8082.
- Config file: application/src/main/resources/application.yaml.

## Networking and Deployment Rules
- Docker-first: all runtime assumptions are container-based.
- Use Docker Compose service names for inter-service communication (for example: http://product-service:8082).
- Do not use localhost for container-to-container calls.
- Client flows should go through API Gateway; direct service calls are internal/debug only.

## API Contract Rules
- OpenAPI source of truth: ../../docs/api-specs/product-service.yaml.
- Keep response envelope consistent: ApiResponse { code, message, result }.
- Keep GET /health returning {"status":"ok"}.
- When changing endpoints, update code and OpenAPI in the same task.

## Domain and Coding Rules
- Tactical DDD layering is required for core business code:
	- domain: entities, value objects, domain services, repository interfaces. No Spring/JPA/Web dependencies.
	- application: use cases and orchestration logic. Depends on domain.
	- infrastructure: persistence adapters, external clients, framework implementations. Implements domain/application ports.
	- interfaces: REST controllers and request/response transport adapters.
- Dependency direction must follow: interfaces -> application -> domain <- infrastructure.
- Business rules belong to domain or application layers, never inside controllers.
- Validate inputs and return consistent error responses.
- Use environment variables for deploy-specific configuration; never hardcode secrets.
- Keep changes bounded to Catalog context unless explicitly requested.


## Required Sync Checklist
When modifying Product Service behavior, synchronize all of:
1. application/src/main/java code.
2. ../../docs/api-specs/product-service.yaml.
3. ../../docs/analysis-and-design-ddd.md if business boundary changes.
4. ../../docs/architecture.md if architecture assumptions change.
5. readme.md in this service if behavior or runbook changes.

## Guardrails
- Do not introduce shared-database coupling.
- Do not bypass gateway assumptions in user-facing examples.
- Do not make breaking API changes without updating the OpenAPI contract.
