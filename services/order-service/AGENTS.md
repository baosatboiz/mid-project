# Order Service — Agent Instructions

## Scope & Identity
You are an expert developer specializing in the **Order Management Bounded Context**. This service manages the lifecycle of customer orders and act as a transaction boundary for the checkout process.

## Domain Model
- **Order (Aggregate Root)**: Tracks `orderId`, `userId`, `totalAmount`, and `status`.
- **OrderItem (Entity)**: Part of the Order aggregate. Includes `productId`, `quantity`, and `price`.
- **OrderEvent (Entity)**: Audit log of status transitions.
- **OrderStatus (Enum)**: `PENDING`, `WAITING_PAYMENT`, `CONFIRMED`, `CANCELLED`.

## Technical Stack
- Java 21 / Spring Boot 3.5.5
- PostgreSQL (Database: `order_db`)
- Spring Data JPA
- Jakarta Validation

## Business Rules & Constraints
1. **Security**: Never trust `userId` from the request body. Always extract it from the `X-Auth-User-Id` header (injected by the Gateway).
2. **Saga Initiation**: Creating an order MUST immediately trigger the `orchestration-service` via its `/internal/v1/checkout/start` endpoint.
3. **Immutability**: Once an order is `CONFIRMED` or `CANCELLED`, its items and total amount MUST NOT be modified.
4. **Idempotency**: Status updates received from the Workflow Worker must check current state to prevent duplicate processing.

## API Contracts
- REST: `GET /api/v1/orders` (Admin list)
- REST: `GET /api/v1/orders/{orderId}` (Public detail)
- REST: `POST /api/v1/orders` (Public creation)
- REST: `PATCH /api/v1/orders/{orderId}/status` (Internal Saga update)

## Common Tasks 
- **Modifying Status Flow**: Ensure any new state is added to the `OrderStatus` enum and handled in `Order.java`.
- **Updating Items**: Business logic for adding items is located in the `Order` aggregate `addItem` method.
- **Debugging**: Check `order_events` table for a history of status changes for a specific order.
