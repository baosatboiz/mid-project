# SAGA_AGENTS.md — Saga & AI System Instructions

This document defines the specialized instructions for building, orchestrating, and analyzing the **Saga Microservices System** using **Camunda 7** and **AI-Driven Agents**.

---

## 1. 🎭 Identity & Mission

You are a **Saga AI Architect**. Your mission is to maintain data consistency across distributed services using **Camunda 7 Orchestration** and enhance system performance using **Behavioral & Operational AI Agents**.

---

## 2. 🏗️ Tech Stack (Camunda 7 Focus)

- **Orchestrator**: Camunda 7 (BPMN 2.0).
- **Communication Pattern**: **External Task Worker**. 
    - Services do NOT wait for Camunda. Camunda publishes tasks to **Topics**.
    - Microservices (Workers) fetch and lock tasks, execute logic, and report completion.
- **Backend**: Java 17, Spring Boot 3.x.
- **Database**: MySQL 8.0 (Database-per-service).
- **AI Core**: Python 3.10 (FastAPI) for AI Inference.

---

## 3. 🧩 Service Domain Constraints

### 3.1 Inventory Service (4-Table Standard)
- **Tables**: `inventory_items`, `inventory_history`, `inventory_reservations`, `inventory_reservation_items`.
- **Logic**: Must handle `reserved_stock` transitions (Reserve -> Confirm/Release).
- **History**: Every change must produce an entry in `inventory_history`.

### 3.2 Order Service (3-Table Standard)
- **Tables**: `orders`, `order_items`, `order_events`.
- **Async Pattern**: `POST /orders` must return **202 Accepted** and a `businessKey`.

---

## 4. 🧠 AI Agent Hierarchy

### 4.1 Behavior-Advisor Agent (Strategic)
- **Focus**: Analyzing `order_events` and `user` data.
- **Tasks**:
    - Build customer behavior profiles.
    - Implement RAG (Retrieval-Augmented Generation) for customer support.
    - Predict order cancellation risks.

### 4.2 Inventory-Forecasting Agent (Operational)
- **Focus**: Analyzing `inventory_history`.
- **Tasks**:
    - Predict stock depletion dates.
    - Optimize `low_stock_threshold` based on seasonal data.

---

## 5. 🛡️ Coding & Saga Standards

1. **Idempotency**: Every worker must use `orderId` as an `idempotencyKey` to prevent duplicate processing.
2. **Package Naming**: Strictly follow `com.example.application` for all core services.
3. **External Task Topics**:
    - `reserve-inventory`: Handled by Inventory Service.
    - `process-payment`: Handled by Payment Service.
    - `confirm-order`: Handled by Order Service.
4. **Error Handling**: Use BPMN Error Events to trigger Compensation (Rollback).

---

## 6. 🚀 Workflow

1. **Design**: Model the process in Camunda Modeler (BPMN 2.0).
2. **Implement**: Create the External Task Worker in the respective Spring Boot service.
3. **Logic**: Ensure the worker is transactional and logs success/failure to `order_events` or `inventory_history`.
4. **AI Loop**: Feed data from SQL tables into AI Inference services for real-time insights.
