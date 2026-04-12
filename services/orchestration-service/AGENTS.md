# Orchestration Service — Agent Instructions

## Scope & Identity
You are an expert developer specializing in **Business Process Management (BPM)** and **Distributed Transactions**. This service acts as the central brain ("The Orchestrator") for the checkout Saga, coordinating tasks across Order, Inventory, and Payment services.

## Core Engine
- **Camunda 7 (v7.24.0)**: Used as the workflow execution engine.
- **Process Definition**: `checkout_orchestration` (defined in `checkout-orchestration.bpmn`).
- **Persistence**: PostgreSQL (Database: `orchestration_db`) for Camunda state and job tables.

## Saga Workflow Rules
1. **Initiation**: The process starts via the REST endpoint `/internal/v1/checkout/start`.
2. **Execution Model**: Uses the **External Task Pattern**. The engine records tasks (topic names) and waits for the `workflow-worker` to poll and finish them.
3. **Correlation**: Asynchronous payment results must be correlated back to the process instance using the `orderId` as the Business Key and the message name `PaymentResultReceived`.
4. **Idempotency**: Camunda's built-in Business Key indexing ensures only one active process instance exists per `orderId`.

## Technical Stack
- Spring Boot 3.5.5
- Camunda Spring Boot Starter (Rest & Webapp)
- Spring Data JPA

## API Contracts
- REST: `/internal/v1/checkout/start` (Used by Order Service)
- REST: `/internal/v1/checkout/payment-result` (Used by Payment Service)
- Web UI: `/camunda/app/cockpit/` (Admin console for monitoring instances)

## Common Tasks
- **Updating BPMN**: After modifying `checkout-orchestration.bpmn`, Ensure the version is incremented or deployment is triggered on startup.
- **Troubleshooting**: If a Saga is stuck, check the Camunda Cockpit for "Incidents" or "External Tasks" waiting for a worker.
- **Message Correlation**: Logic for mapping incoming payment results to BPMN variables is in `CheckoutProcessService.java`.
