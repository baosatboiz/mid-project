# Inventory Service

This service handles stock management, product inventory levels, and holds/reservations for orders using the Saga Pattern (Orchestration).

## Endpoints

### Health Check
- `GET /health`: Returns `{"status": "ok"}`

### Inventory Management
- `GET /api/v1/inventory/{productId}`: Get current stock snapshot.
- `GET /api/v1/inventory`: List inventory items with filtering and pagination.
- `POST /api/v1/inventory/stock-in`: Add stock to a product.
- `PUT /api/v1/inventory/{productId}`: Update inventory configuration (thresholds, etc.).

### Saga Operations
- `POST /api/v1/inventory/reserve`: Reserve stock for an order (Pessimistic hold).
- `POST /api/v1/inventory/confirm`: Commit reserved stock (Final sale).
- `POST /api/v1/inventory/release`: Release reserved stock (Compensation).
- `GET /api/v1/inventory/reserved/{orderId}`: Check reservation status for an order.

## Tech Stack
- Java 17
- Spring Boot 3.4
- Spring Data JPA
- PostgreSQL
- Lombok

## Database
Uses PostgreSQL as the primary database. Configuration via environment variables:
- `DB_HOST`
- `DB_PORT`
- `DB_NAME`
- `DB_USERNAME`
- `DB_PASSWORD`
