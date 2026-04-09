# 📊 Analysis and Design — Business Process Automation Solution

**Goal**: Analyze the **Order Management & Stock Fulfillment** process and design a service-oriented automation solution using **Saga Orchestration** with **Camunda**.
**Scope**: 4–6 week assignment — Focus on decentralized consistency between Order, Inventory, and Payment services.

**References:**
- *Service-Oriented Architecture: Analysis and Design for Services and Microservices* — Thomas Erl (2nd Edition)
- *Microservices Patterns: With Examples in Java* — Chris Richardson
- *Bài tập — Phát triển phần mềm hướng dịch vụ* — Hung Dang (2024)

---

## Part 1 — Analysis Preparation

### 1.1 Business Process Definition

- **Domain**: E-commerce / Supply Chain
- **Business Process**: Automated Ordering & Inventory Synchronization
- **Actors**: 
    - **Customer**: Places orders and views status.
    - **Camunda Orchestrator**: Manages the life-cycle and distributed transaction.
    - **Inventory System**: Manages product availability.
- **Scope**: Covers order creation, stock reservation, payment processing (simulated), and final stock commitment or compensation.

**Process Diagram:**
```mermaid
graph TD
    A[Customer: Place Order] --> B[Order: PENDING]
    B --> C{Start Camunda Saga}
    C --> D[Inventory: Reserve Stock]
    D --> E[Payment: Process Payment]
    E -- Success --> F[Inventory: Confirm Stock]
    F --> G[Order: COMPLETED]
    E -- Failure --> H[Inventory: Release Stock]
    H --> I[Order: CANCELLED]
```

### 1.2 Existing Automation Systems

| System Name | Type | Current Role | Interaction Method |
|-------------|------|--------------|--------------------|
| Legacy Ops | Manual | Inventory is currently updated manually via Excel. | Manual |

### 1.3 Non-Functional Requirements

| Requirement | Description |
|-------------|-------------|
| **Idempotency** | Crucial for Saga retries; each API must handle duplicate requests identically via `Idempotency-Key` or `orderId`. |
| **Consistency** | Eventual consistency ensured by Camunda compensation logic within a distributed environment. |
| **Availability** | High availability of the Inventory service is required to prevent blocking checkout entry. |
| **Performance** | Response time for standard check-stock and reservation steps must be < 500ms. |

---

## Part 2 — REST/Microservices Modeling

### 2.1 Decompose Business Process & 2.2 Filter Unsuitable Actions

| # | Action | Actor | Description | Suitable? |
|---|--------|-------|-------------|-----------|
| 1 | Browse Catalog | Customer | View products and prices. | ✅ |
| 2 | Create Order record | Order Service | Save order with `PENDING` status. | ✅ |
| 3 | Start Saga Workflow | Camunda | Trigger the orchestration process. | ✅ |
| 4 | Check stock & Reserve | Inventory | Deduct from `available` and add to `reserved`. | ✅ |
| 5 | Physical Inspection | Staff | Manual check of product quality in shelf. | ❌ (Manual) |
| 6 | Process Payment | Payment | Debit funds from user account. | ✅ |
| 7 | Confirm Stock Deduction| Inventory | Delete from `reserved` and update total inventory. | ✅ |
| 8 | Compensate Release | Inventory | Roll back stock if payment fails. | ✅ |

### 2.3 Entity Service Candidates

| Entity | Service Candidate | Agnostic Actions |
|--------|-------------------|------------------|
| Inventory Item | **Inventory Service** | Reserve stock, Release stock, Confirm deduction, Check stock. |
| Payment Record | **Payment Service** | Process payment, Refund. |

### 2.4 Task Service Candidate

| Non-agnostic Action | Task Service Candidate |
|---------------------|------------------------|
| Create Order & Invoke Saga | **Order Service** |
| Coordinate Workflow Transitions | **Camunda Orchestrator** |

### 2.5 Identify Resources

| Entity / Process | Resource URI |
|------------------|--------------|
| Order Management | `/api/v1/orders` |
| Stock Actions | `/api/v1/inventory/reserve`, `/api/v1/inventory/confirm`, `/api/v1/inventory/release` |
| Stock Query | `/api/v1/inventory/{productId}` |
| Payment Core | `/api/v1/payments/process` |

### 2.6 Associate Capabilities with Resources and Methods

| Service Candidate | Capability | Resource | HTTP Method |
|-------------------|------------|----------|-------------|
| **Order Service** | Init Order | `/api/v1/orders` | POST |
| **Order Service** | Sync Status | `/api/v1/orders/{id}/status` | PATCH |
| **Order Service** | Compensate order| `/api/v1/orders/{id}/compensation` | POST |
| **Inventory Service**| Reserve Stock | `/api/v1/inventory/reserve` | POST |
| **Inventory Service**| Confirm Stock | `/api/v1/inventory/confirm` | POST |
| **Inventory Service**| Release Stock | `/api/v1/inventory/release` | POST |

### 2.7 Utility Service & Microservice Candidates

| Candidate | Type | Justification |
|-----------|------|---------------|
| **Camunda Platform**| Utility | Cross-cutting workflow logic and retry mechanism. |
| **Order Service** | Microservice | Domain-specific logic for sales and customer orders. |
| **Inventory Service**| Microservice | Specialized logic for warehouse and stock consistency. |

### 2.8 Service Composition Candidates (Saga Interaction Diagram)

```mermaid
sequenceDiagram
    participant C as Customer
    participant O as Order Service
    participant BPM as Camunda Orchestrator
    participant I as Inventory Service

    C->>O: POST /api/v1/orders
    O->>BPM: Start Saga Flow (orderId)
    O-->>C: 202 Accepted (Order Pending)
    
    BPM->>I: POST /api/v1/inventory/reserve
    I-->>BPM: 200 OK (Qty moved to reserved)
    
    Note over BPM: Other Steps (Payment...)
    
    alt Success Case
        BPM->>I: POST /api/v1/inventory/confirm
        BPM->>O: PATCH /api/v1/orders/{id}/status (COMPLETED)
    else Failure Case
        BPM->>I: POST /api/v1/inventory/release
        BPM->>O: POST /api/v1/orders/{id}/compensation (CANCELLED)
    end
```

---

## Part 3 — Service-Oriented Design

### 3.1 Uniform Contract Design

**Service A — Order Service:**

| Endpoint | Method | Description | Request Body | Response Codes |
|----------|--------|-------------|--------------|----------------|
| `/api/v1/orders` | POST | Create order & Start Saga | `{customerId, items[]}` | 202, 400 |
| `/api/v1/orders/{id}/status` | PATCH | Update Status (From Saga) | `{status}` | 200, 404 |
| `/api/v1/orders/{id}/compensation`| POST | Cancel/Compensate Order | `{reason}` | 200, 404 |

**Service B — Inventory Service:**

| Endpoint | Method | Description | Request Body | Response Codes |
|----------|--------|-------------|--------------|----------------|
| `/api/v1/inventory/reserve` | POST | Lock stock for order | `{orderId, items[]}` | 200, 409 |
| `/api/v1/inventory/confirm` | POST | Commit stock deduction | `{orderId}` | 200, 404 |
| `/api/v1/inventory/release` | POST | Unlock/Rollback stock | `{orderId, reason}` | 200, 404 |
| `/api/v1/inventory/{id}`| GET | Get stock status | - | 200, 404 |

### 3.2 Service Logic Design

**Inventory Service:**
- Implements **Atomic Updates** to prevent race conditions during concurrent reservations.
- Records all actions in `inventory_reservation` table to support idempotency (lookup by `orderId`).
- Ensures stock levels never drop below zero.

**Order Service:**
- Decouples order ingestion from transaction completion using **Asynchronous Processing**.
- Delegates all complex state transitions to the **Camunda Engine**.
- Maintain order metadata and history in `order_items` table.