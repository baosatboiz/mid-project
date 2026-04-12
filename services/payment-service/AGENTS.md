# Payment Service — Agent Instructions

## Scope & Identity
You are an expert developer specializing in the **Payment Management Bounded Context**. This service manages payments, callback handling, and coordinates with the Saga Orchestrator. It strictly owns the `payments` and `payment_events` data, and operates on port **8085**.

## Domain Model
- **Payment (Aggregate Root)**: Tracks `paymentId`, `orderId` (Saga unique business key), `amount`, `paymentMethod`, `status` (PENDING / SUCCEEDED / FAILED), `transactionId` (nullable, on success), and `failureReason` (nullable).
- **PaymentStatus (Value Object/Enum)**: Handled via safe transitions: `PENDING → SUCCEEDED` (via markSucceeded) and `PENDING → FAILED` (via markFailed). Transitions from terminal states (SUCCEEDED/FAILED) are strictly prohibited.
- **Domain Events**: Records representing state changes including `PaymentInitiated` (creation), `PaymentSucceeded` (callback success), and `PaymentFailed` (callback failure).

## Technical Stack
- Java 21 / Spring Boot 3.5.0
- PostgreSQL (Database: `payment_db`, strictly isolated as Database-per-Service)
- Spring Data JPA (`spring.jpa.hibernate.ddl-auto=update`)
- Camunda REST API (for orchestration correlation)

## Business Rules & Constraints
1. **Isolation & Integrity**: Do not access tables of any other service. Maintain a pure POJO domain layer (no external or framework dependencies).
2. **State Encapsulation**: All state mutations must be executed strictly through the methods of the `Payment` aggregate root.
3. **Saga Correlation**: Correlation to Camunda (`POST /engine-rest/message`) **MUST occur only after a successful database save**.
4. **Error Handling**: If Saga correlation fails, system must throw `ApplicationError.CORRELATION_FAILED`, returning internal code `5000` (HTTP 500).
5. **Internal Error Codes**: 
   - `7001` - `PAYMENT_NOT_FOUND` (HTTP 404)
   - `7002` - `MISSING_REQUIRED_FIELD` (HTTP 400)
   - `7003` - `INVALID_PAYMENT_STATE` (HTTP 409)
   - `5000` - `CORRELATION_FAILED` (HTTP 500)

## API Contracts
Reference the complete Open API spec at: [`docs/api-specs/payment-service.yaml`](../../docs/api-specs/payment-service.yaml). Remember to update the yaml and `readme.md` whenever an endpoint is modified or added.
- **REST:** `POST /api/v1/payments/initiate` — Initiate a payment, returning a 201 (PENDING state).
- **REST:** `POST /api/v1/payments/mock-result` — Mock a webhook callback and correlate with the Saga, returning a 200.
- **REST:** `GET /api/v1/payments/{paymentId}` — Lookup a payment transaction.
- **REST:** `GET /health` — General health check.

## Saga Flow Summary
```mermaid
sequenceDiagram
    participant W as Workflow Worker
    participant P as Payment Service
    participant C as Camunda

    W->>P: POST /api/v1/payments/initiate {orderId, amount, paymentMethod}
    P-->>W: 201 {paymentId, status=PENDING}

    Note over C,P: Waiting state for Payment Callback

    W->>P: POST /api/v1/payments/mock-result {paymentId, status=SUCCEEDED/FAILED}
    P->>P: markSucceeded() / markFailed()
    P->>C: POST /engine-rest/message {messageName=payment-message, businessKey=orderId}
    P-->>W: 200 {updatedPayment}
```

## Common Tasks
- **Orchestration Integration**: Ensure `payment-message` correlation calls with Camunda correctly map the `orderId` to the `businessKey` for the Workflow Worker.
- **Mocking/Testing**: Simulate external provider responses during Saga flows by manually invoking the `mock-result` endpoint.
