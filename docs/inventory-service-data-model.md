# Inventory Service Data Model

## Scope

This contract assumes phase 1 uses a single stock bucket per product.
If multi-warehouse stock is required later, change the business key from `product_id`
to `(product_id, warehouse_code)` before implementing controllers and repositories.

## Core Rules

- `totalStock` is derived, not persisted.
- `totalStock = availableStock + reservedStock`
- `availableStock >= 0`
- `reservedStock >= 0`
- low stock is defined as `availableStock <= lowStockThreshold`
- `PUT /api/v1/inventory/{productId}` updates config only, never stock counters
- `orderId` is the business key for saga idempotency

## State Machine

Reservation lifecycle:

`NOT_FOUND -> RESERVED -> CONFIRMED`

`NOT_FOUND -> RESERVED -> RELEASED`

Terminal states:

- `CONFIRMED`
- `RELEASED`

Rules:

- `reserve` with the same `orderId` and same item payload returns the existing reservation
- `reserve` with the same `orderId` and different payload returns `409`
- `confirm` on `CONFIRMED` returns the same response
- `release` on `RELEASED` returns the same response
- `confirm` on `RELEASED` returns `409`
- `release` on `CONFIRMED` returns `409`

## Tables

### 1. inventory_item

Purpose:
Current stock snapshot per product.

Recommended columns:

| Column | Type | Null | Notes |
|---|---|---|---|
| product_id | varchar(64) | no | PK |
| available_stock | bigint | no | default 0, check >= 0 |
| reserved_stock | bigint | no | default 0, check >= 0 |
| low_stock_threshold | bigint | no | default 0, check >= 0 |
| warehouse_code | varchar(50) | no | default `MAIN` |
| warehouse_name | varchar(255) | yes | display metadata |
| is_active | boolean | no | default true |
| version | bigint | no | for optimistic locking if used |
| created_at | timestamp | no | |
| updated_at | timestamp | no | |

Derived fields:

- `total_stock = available_stock + reserved_stock`
- `status = INACTIVE` when `is_active = false`
- `status = OUT_OF_STOCK` when `is_active = true` and `available_stock = 0`
- `status = LOW_STOCK` when `is_active = true` and `available_stock > 0` and `available_stock <= low_stock_threshold`
- `status = IN_STOCK` when `is_active = true` and `available_stock > low_stock_threshold`

Recommended indexes:

- PK on `product_id`
- index on `is_active`
- index on `(is_active, available_stock, low_stock_threshold)`
- index on `updated_at`

### 2. inventory_reservation

Purpose:
Parent reservation record keyed by order.

Recommended columns:

| Column | Type | Null | Notes |
|---|---|---|---|
| reservation_id | uuid | no | PK |
| order_id | varchar(64) | no | unique business key |
| status | varchar(20) | no | `RESERVED`, `CONFIRMED`, `RELEASED` |
| note | varchar(500) | yes | reserve note |
| release_reason | varchar(255) | yes | set on release |
| reserved_at | timestamp | no | |
| confirmed_at | timestamp | yes | |
| released_at | timestamp | yes | |
| created_at | timestamp | no | |
| updated_at | timestamp | no | |

Recommended indexes:

- unique index on `order_id`
- index on `status`
- index on `updated_at`

Important note:

- This table is the source of truth for saga idempotency.
- Do not use a standalone `idempotency_store` table as the primary business state for reserve/confirm/release.
- A generic request dedup table is optional later, but not required for phase 1.

### 3. inventory_reservation_item

Purpose:
Line items reserved for one order.

Recommended columns:

| Column | Type | Null | Notes |
|---|---|---|---|
| reservation_item_id | uuid | no | PK |
| reservation_id | uuid | no | FK to `inventory_reservation` |
| product_id | varchar(64) | no | FK to `inventory_item.product_id` |
| quantity | bigint | no | check > 0 |
| created_at | timestamp | no | |

Recommended indexes:

- unique index on `(reservation_id, product_id)`
- index on `product_id`

### 4. inventory_history

Purpose:
Audit log for every stock mutation and config change.

Recommended columns:

| Column | Type | Null | Notes |
|---|---|---|---|
| history_id | uuid | no | PK |
| product_id | varchar(64) | no | |
| order_id | varchar(64) | yes | saga reference |
| reservation_id | uuid | yes | FK to `inventory_reservation` |
| event_type | varchar(30) | no | `STOCK_IN`, `RESERVE`, `CONFIRM`, `RELEASE`, `CONFIG_UPDATE`, `MANUAL_ADJUST` |
| quantity | bigint | no | changed quantity, allow 0 for `CONFIG_UPDATE` |
| available_before | bigint | no | |
| available_after | bigint | no | |
| reserved_before | bigint | no | |
| reserved_after | bigint | no | |
| total_after | bigint | no | derived snapshot after mutation |
| source | varchar(20) | no | `ADMIN`, `SAGA`, `SYSTEM` |
| reference_code | varchar(128) | yes | GRN code, external ref, etc. |
| note | text | yes | |
| actor | varchar(128) | yes | admin username or service name |
| idempotency_key | varchar(128) | yes | mostly for saga calls |
| created_at | timestamp | no | |

Recommended indexes:

- index on `(product_id, created_at desc)`
- index on `(order_id, created_at desc)`
- index on `(reservation_id, created_at desc)`
- index on `event_type`

## Transaction Rules

### Reserve

1. Validate `Idempotency-Key == orderId`.
2. Look up `inventory_reservation` by `order_id`.
3. If found:
   - if payload matches existing reservation items, return existing reservation
   - if payload differs, return `409`
4. Sort requested items by `product_id` before locking to reduce deadlock risk.
5. Lock all `inventory_item` rows involved in the request.
6. Validate every item:
   - product exists
   - product is active
   - `available_stock >= quantity`
7. Apply mutation per item:
   - `available_stock -= quantity`
   - `reserved_stock += quantity`
8. Insert `inventory_reservation` + `inventory_reservation_item`
9. Insert one `inventory_history` row per product with event `RESERVE`
10. Commit once

### Confirm

1. Validate `Idempotency-Key == orderId`.
2. Lock `inventory_reservation` by `order_id`.
3. If not found, return `404`.
4. If status is `CONFIRMED`, return existing reservation.
5. If status is `RELEASED`, return `409`.
6. Lock all related `inventory_item` rows.
7. Apply mutation per item:
   - `reserved_stock -= quantity`
8. Update reservation status to `CONFIRMED`.
9. Insert one `inventory_history` row per product with event `CONFIRM`
10. Commit once

### Release

1. Validate `Idempotency-Key == orderId`.
2. Lock `inventory_reservation` by `order_id`.
3. If not found, return `404`.
4. If status is `RELEASED`, return existing reservation.
5. If status is `CONFIRMED`, return `409`.
6. Lock all related `inventory_item` rows.
7. Apply mutation per item:
   - `reserved_stock -= quantity`
   - `available_stock += quantity`
8. Update reservation status to `RELEASED`.
9. Insert one `inventory_history` row per product with event `RELEASE`
10. Commit once

### Stock In

1. Lock `inventory_item` by `product_id`.
2. If not found, return `404`.
3. If inactive, return `409`.
4. Apply mutation:
   - `available_stock += quantity`
5. Insert one `inventory_history` row with event `STOCK_IN`
6. Commit once

## API-to-Model Mapping

| API | Main tables |
|---|---|
| `GET /api/v1/inventory/{productId}` | `inventory_item` |
| `GET /api/v1/inventory` | `inventory_item` |
| `PUT /api/v1/inventory/{productId}` | `inventory_item`, `inventory_history` |
| `POST /api/v1/inventory/stock-in` | `inventory_item`, `inventory_history` |
| `GET /api/v1/inventory/low-stock` | `inventory_item` |
| `GET /api/v1/inventory/history/{productId}` | `inventory_history` |
| `POST /api/v1/inventory/reserve` | `inventory_item`, `inventory_reservation`, `inventory_reservation_item`, `inventory_history` |
| `POST /api/v1/inventory/confirm` | `inventory_item`, `inventory_reservation`, `inventory_reservation_item`, `inventory_history` |
| `POST /api/v1/inventory/release` | `inventory_item`, `inventory_reservation`, `inventory_reservation_item`, `inventory_history` |
| `GET /api/v1/inventory/reserved/{orderId}` | `inventory_reservation`, `inventory_reservation_item` |

## What Not To Do

- Do not persist `total_stock` as an independent source of truth.
- Do not allow `confirm` or `release` to accept product/quantity deltas from the caller.
- Do not update stock counters in the config endpoint.
- Do not use `existsById(orderId)` alone as idempotency logic.
- Do not allow `reserved_stock` to become negative.
