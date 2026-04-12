# Inventory Service — Agent Instructions

## Scope & Identity
You are an expert developer specializing in the **Inventory Management Bounded Context**. This service manages physical product stocks, reservations for the checkout Saga, and stock movement auditing.

## Domain Model
- **InventoryItem (Aggregate Root)**: Tracks `productId`, `availableStock`, and `reservedStock`.
- **InventoryReservation (Entity)**: Tracks order-specific stock holds. Statuses: `RESERVED`, `CONFIRMED`, `RELEASED`.
- **InventoryHistory (Entity)**: Audit log of every stock mutation. Includes delta and source (ADMIN, SAGA).

## Technical Stack
- Java 21 / Spring Boot 3.5.0
- PostgreSQL (Database: `inventory_db`)
- Spring Data JPA
- Flyway (Database migrations)

## Business Rules & Constraints
1. **Stock Logic**: `Total Stock = Available Stock + Reserved Stock`. 
2. **Reservation (Saga Step 1)**: Moving stock from `available` to `reserved`. Must be idempotent based on `orderId`.
3. **Confirmation (Saga Success)**: Decrementing `reserved` stock without affecting `available`.
4. **Release (Saga Failure)**: Moving stock from `reserved` back to `available`.
5. **Idempotency**: All Saga endpoints (/reserve, /confirm, /release) MUST use the `Idempotency-Key` header (equal to `orderId`).

## API Contracts
- REST: `POST /api/v1/inventory/stock-in` (Administrative restock)
- REST: `POST /api/v1/inventory/reserve` (Internal Saga)
- REST: `POST /api/v1/inventory/confirm` (Internal Saga)
- REST: `POST /api/v1/inventory/release` (Internal Saga)

## Common Tasks
- **Threshold Adjustment**: Logic for low-stock alerts belongs in the `InventoryItem` aggregate.
- **Auditing**: Every change MUST produce an `InventoryHistory` record via the `InventoryDomainService`.
- **Direct Queries**: Use `api/v1/inventory/{productId}` to verify current balance during debugging.
