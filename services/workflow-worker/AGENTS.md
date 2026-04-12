# Workflow Worker — Agent Instructions

## Scope & Identity
You are an expert developer specializing in **Microservices Communication** and **External Task Execution**. This service is the "Execution Arm" of the Saga Orchestrator. It polls tasks from Camunda and executes REST calls to backend services to advance the Saga state.

## Core Mechanism
- **Camunda External Task Client**: Periodically polls the `orchestration-service` for pending tasks.
- **Topic Subscription**: Subscribes to specific topics defined in the BPMN (e.g., `reserve-inventory`, `confirm-order`).

## Service Responsibilities
1. **Task Execution**: Maps Camunda task variables to service-specific DTOs and calls the target API.
2. **Error Handling**: If a sub-service call fails, the worker reports a "Failure" to Camunda with a retry count or raises a BPMN Error for compensation.
3. **Status Reporting**: Upon success, it completes the task in Camunda, allowing the process to move to the next node.

## Handled Topics & Service Mapping
| BPMN Topic | Target Action | Target Service |
|------------|---------------|----------------|
| `reserve-inventory` | `POST /api/v1/inventory/reserve` | `inventory-service` |
| `update-order-waiting-payment` | `PATCH /api/v1/orders/{id}/status` | `order-service` |
| `confirm-inventory` | `POST /api/v1/inventory/confirm` | `inventory-service` |
| `confirm-order` | `PATCH /api/v1/orders/{id}/status` | `order-service` |
| `release-inventory` | `POST /api/v1/inventory/release` | `inventory-service` |
| `cancel-order` | `PATCH /api/v1/orders/{id}/status` | `order-service` |

## Technical Stack
- Java 21 / Spring Boot 3.5.5
- Camunda External Task Client
- RestTemplate / RestClient for inter-service calls

## Common Tasks
- **Adding a New Saga Step**: If a new node is added to the BPMN, you MUST add a corresponding `@ExternalTaskSubscription` or handler logic in this service.
- **Handling Timeouts**: Distributed transaction timeouts are managed by Camunda, but the worker must handle network timeouts gracefully.
- **Debugging**: Monitor logs to see which tasks are being pulled and any REST errors from downstream services.
