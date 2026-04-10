# 📊 Microservices System — Analysis and Design (Saga Synchronization)

Tài liệu này tổng hợp toàn bộ phân tích nghiệp vụ và thiết kế hướng dịch vụ dựa trên mã nguồn thực tế của hệ thống Order, Inventory và cơ chế điều phối Camunda 7.

**References:**
1. *Service-Oriented Architecture: Analysis and Design for Services and Microservices* — Thomas Erl (2nd Edition)
2. *Microservices Patterns: With Examples in Java* — Chris Richardson
3. *Bài tập — Phát triển phần mềm hướng dịch vụ* — Hung DN (2024)

---

## 1. 🎯 Problem Statement

- **Domain**: Thương mại điện tử (E-commerce).
- **Bài toán**: Đảm bảo tính nhất quán dữ liệu (Data Consistency) giữa kho hàng và đơn hàng trong môi trường phân tán. Hệ thống cần giải quyết vấn đề "Giữ chỗ kho" (Stock Reservation) và tự động hoàn trả (Compensation) nếu quy trình thanh toán thất bại.
- **Đối tượng sử dụng**: 
    - **Khách hàng**: Đặt hàng và theo dõi trạng thái.
    - **Hệ thống điều phối (Camunda 7)**: Tự động hóa việc giữ hàng/thanh toán.
- **Phạm vi**: Bao gồm các nghiệp vụ cốt lõi từ lúc tạo đơn hàng đến khi chốt kho thành công hoặc bồi hoàn khi có lỗi.

---

## 2. 🧩 Service-Oriented Analysis

### 2.1 Business Process Decomposition

| Step | Activity                 | Actor       | Description                                        |
|------|--------------------------|-------------|----------------------------------------------------|
| 1    | Submit Order             | Customer    | Gửi yêu cầu đặt hàng tới Order Service.            |
| 2    | Start Saga Instance      | Order Svc   | Lưu đơn PENDING và kích hoạt quy trình Camunda 7.  |
| 3    | Reserve Stock (External) | Inventory   | Inventory Worker nhận Task và giữ hàng (4 bảng).   |
| 4    | Process Payment          | Payment Svc | Thanh toán dựa trên tổng tiền của đơn hàng.        |
| 5    | Confirm Order            | Order Svc   | Chuyển trạng thái đơn hàng sang CONFIRMED.         |

### 2.2 Entity Identification (7 Tables Synthesis)

Dưới đây là chi tiết các thực thể được trích xuất trực tiếp từ mã nguồn Java hiện tại:

**A. Inventory Service (4 Tables)**
1. **`inventory_item`**: Quản lý tồn kho hiện thực.
   - Trường: `product_id` (PK), `available_stock`, `reserved_stock`, `low_stock_threshold`, `version` (Optimistic Lock).
2. **`inventory_history`**: Lưu vết biến động kho và đảm bảo tính Idempotency.
   - Trường: `history_id`, `product_id`, `order_id`, `event_type` (RESERVE, CONFIRM, RELEASE), `available_before/after`, `idempotency_key`.
3. **`inventory_reservation`**: Quản lý phiếu giữ hàng.
   - Trường: `reservation_id`, `order_id` (Unique), `status` (RESERVED, CONFIRMED, RELEASED).
4. **`inventory_reservation_item`**: Chi tiết sản phẩm trong phiếu giữ hàng.
   - Trường: `reservation_item_id`, `reservation_id` (FK), `product_id`, `quantity`.

**B. Order Service (3 Tables)**
1. **`orders`**: Quản lý vòng đời đơn hàng.
   - Trường: `order_id` (PK), `user_id`, `status` (PENDING, PAID, CONFIRMED, ...), `total_amount`.
2. **`order_items`**: Chi tiết sản phẩm của đơn hàng.
   - Trường: `id`, `order_id` (FK), `product_id`, `quantity`, `price`.
3. **`order_events`**: Lưu vết dòng sự kiện phục vụ giám sát SAGA.
   - Trường: `id`, `order_id`, `event_type`, `description`.

---

## 3. 🔄 Service-Oriented Design

### 3.1 Service Inventory

| Service          | Responsibility                                  | Type          |
|------------------|-------------------------------------------------|---------------|
| **Order Svc**    | Tiếp nhận đơn hàng, quản lý trạng thái, khởi chạy SAGA. | Entity / Task |
| **Inventory Svc**| Quản lý kho, thực hiện giữ/trả hàng dựa trên logic 4 bảng. | Entity / Task |
| **Camunda 7**    | Bộ điều phối (Orchestrator) quản lý trạng thái quy trình. | Utility       |

### 3.2 Service Capabilities (Interface Design)

**A. Order Service (Quản lý đơn hàng)**
| Capability | Method | Endpoint | Input | Output |
| :--- | :--- | :--- | :--- | :--- |
| Khởi tạo đơn hàng | POST | `/api/v1/orders` | OrderRequest | 202 Accepted |
| Cập nhật trạng thái | PATCH | `/api/v1/orders/{id}/status` | StatusUpdate | 200 OK |
| Hủy đơn (Bồi hoàn) | POST | `/api/v1/orders/{id}/compensation` | Reason | 200 OK |
| Tra cứu đơn hàng | GET | `/api/v1/orders/{id}` | - | OrderResponse |

**B. Inventory Service (Quản lý kho)**
| Capability | Method | Endpoint | Input | Output |
| :--- | :--- | :--- | :--- | :--- |
| Giữ chỗ sản phẩm | POST | `/api/v1/inventory/reserve` | ReserveRequest | 200 OK / 409 |
| Hủy giữ chỗ | POST | `/api/v1/inventory/release` | ReleaseRequest | 200 OK |
| Xác nhận trừ kho | POST | `/api/v1/inventory/confirm` | ConfirmRequest | 200 OK |
| Kiểm tra tồn kho | GET | `/api/v1/inventory/{productId}` | - | InventorySnapshot |


### 3.3 Service Interactions (Camunda 7 External Task Worker)

```mermaid
sequenceDiagram
    participant C as Customer
    participant O as Order Service
    participant CM as Camunda 7
    participant I as Inventory Service

    C->>O: POST /api/v1/orders
    O->>CM: Start Process (businessKey=orderId)
    O-->>C: 202 Accepted (Order Created)

    loop External Task Worker
        CM->>I: Topic: "reserve-inventory"
        I->>I: Cập nhật available -> reserved (4 bảng)
        I-->>CM: Complete Task
    end

    Note over CM, O: Saga Success path
    CM->>O: Topic: "confirm-order"
    O->>O: Chuyển trạng thái sang CONFIRMED
    O-->>CM: Complete Task
```

---

## 4. 🗄️ Data Ownership & Boundaries

- **Nguyên tắc**: Mỗi service sở hữu DB MySQL riêng. Toàn bộ giao tiếp liên service phải thông qua Camunda Orchestrator hoặc API REST.
- **Tính nhất quán**: Hệ thống sử dụng bảng `inventory_history` và `order_events` để đảm bảo có thể truy vết và bồi hoàn dữ liệu khi có lỗi xảy ra ở bất kỳ bước nào trong SAGA.

---

## 5. 🗄️ Data Model Visualization

### Inventory Service (Mô hình 4 bảng)
```
┌──────────────────┐       ┌────────────────────────┐
│  inventory_item  │◀──────│   inventory_history    │
├──────────────────┤       ├────────────────────────┤
│ product_id (PK)  │       │ history_id (PK)        │
│ available_stock  │       │ idempotency_key (Unique)│
│ reserved_stock   │       │ event_type             │
└──────────────────┘       └────────────────────────┘
```

---

## 6. ❗ Non-Functional Requirements

| Requirement    | Description                                         |
|----------------|-----------------------------------------------------|
| **Idempotency**| Đảm bảo xử lý trùng lặp dựa trên `idempotency_key` và `orderId`.|
| **Performance**| Thời gian phản hồi tạo đơn hàng < 200ms bằng cách xử lý bất đồng bộ qua Camunda.|
| **Scalability**| Các External Task Worker có thể tăng quy mô độc lập để xử lý khối lượng lớn task giữ kho.|
| **Security**   | Bảo mật API bằng JWT và phân quyền người dùng/hệ thống.|