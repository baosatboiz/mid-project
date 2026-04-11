# Payment Service — Agent Instructions

## Scope and Role
You are working inside the **Payment Management Context**.
This service is responsible for handling payment initiations, processing mock payment callback results, and tracking the lifecycle of payment events as part of the overarching Saga Orchestration.

**Important Rule:** Do NOT access databases or services belonging to other bounded contexts (e.g., Order, Inventory). All interactions must happen via Camunda/Saga orchestration or external API contracts.

## Domain Model
- **Payment**: The aggregate root representing a payment transaction.
  - Fields: `paymentId`, `orderId`, `amount`, `paymentMethod`, `status` (PENDING, SUCCEEDED, FAILED), `transactionId`, `failureReason`.
- **PaymentEvent**: Records state changes (e.g., PAYMENT_INITIATED, STATUS_UPDATED).

## API Contracts
Refer to `../../docs/api-specs/payment-service.yaml` for exact OpenAPI specifications.
Key endpoints:
- `POST /api/v1/payments/initiate` - Create a new payment (PENDING).
- `POST /api/v1/payments/mock-result` - Idempotent endpoint to update payment status (SUCCEEDED/FAILED).
- `GET /api/v1/payments/{paymentId}` - Query payment details.
- `GET /health` - Health check.

## Implementation Details
- **Tech Stack**: Spring Boot 3, Spring Data JPA, PostgreSQL, Flyway.
- **Idempotency**: `initiate` and `mock-result` must be safely idempotent, guarding against concurrent race conditions (using `DataIntegrityViolationException`).
- **Data Protection**: Do not expose internal IDs like DB primary keys. Use the generated `paymentId` string (UUID based) for external communication.
