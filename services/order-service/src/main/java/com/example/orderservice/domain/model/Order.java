package com.example.orderservice.domain.model;

import com.example.orderservice.domain.exception.InvalidOrderStateException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Order {

    private final String orderId;
    private final String userId;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private final List<OrderItem> items;
    private final List<OrderEvent> events;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Order(
            String orderId,
            String userId,
            OrderStatus status,
            BigDecimal totalAmount,
            List<OrderItem> items,
            List<OrderEvent> events,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.orderId = orderId;
        this.userId = userId;
        this.status = status;
        this.totalAmount = totalAmount;
        this.items = new ArrayList<>(items);
        this.events = new ArrayList<>(events);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Order create(String userId) {
        Order order = new Order(
                null,
                userId,
                OrderStatus.PENDING,
                BigDecimal.ZERO,
                List.of(),
                List.of(),
                null,
                null
        );
        order.recordEvent("OrderCreated", "Order created for user " + userId);
        return order;
    }

    public static Order reconstitute(
            String orderId,
            String userId,
            OrderStatus status,
            BigDecimal totalAmount,
            List<OrderItem> items,
            List<OrderEvent> events,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        return new Order(orderId, userId, status, totalAmount, items, events, createdAt, updatedAt);
    }

    public void addItem(String productId, Integer quantity, BigDecimal price) {
        ensureStatus(OrderStatus.PENDING, "Items can only be added while order is pending");
        this.items.add(OrderItem.create(productId, quantity, price));
        recalculateTotal();
    }

    public void markCheckoutSagaStarted() {
        ensureStatus(OrderStatus.PENDING, "Checkout saga can only be started from PENDING");
        recordEvent("CheckoutSagaStarted", "Checkout saga started");
    }

    public void markWaitingPayment(String reason) {
        transitionTo(OrderStatus.WAITING_PAYMENT);
        recordEvent("OrderWaitingPayment", defaultReason(reason, "Inventory reserved, waiting for payment"));
    }

    public void confirm(String reason) {
        transitionTo(OrderStatus.CONFIRMED);
        recordEvent("OrderConfirmed", defaultReason(reason, "Order confirmed"));
    }

    public void cancel(String reason) {
        transitionTo(OrderStatus.CANCELLED);
        recordEvent("OrderCancelled", defaultReason(reason, "Order cancelled"));
    }

    private void transitionTo(OrderStatus targetStatus) {
        if (!isTransitionAllowed(targetStatus)) {
            throw new InvalidOrderStateException(
                    "Cannot transition order from " + status + " to " + targetStatus
            );
        }
        this.status = targetStatus;
        this.updatedAt = LocalDateTime.now();
    }

    private boolean isTransitionAllowed(OrderStatus targetStatus) {
        return switch (status) {
            case PENDING -> targetStatus == OrderStatus.WAITING_PAYMENT || targetStatus == OrderStatus.CANCELLED;
            case WAITING_PAYMENT -> targetStatus == OrderStatus.CONFIRMED || targetStatus == OrderStatus.CANCELLED;
            case CONFIRMED, CANCELLED -> false;
        };
    }

    private void ensureStatus(OrderStatus expectedStatus, String message) {
        if (this.status != expectedStatus) {
            throw new InvalidOrderStateException(message + ": current status is " + status);
        }
    }

    private void recordEvent(String eventType, String description) {
        this.events.add(OrderEvent.now(eventType, description));
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        this.updatedAt = LocalDateTime.now();
    }

    private void recalculateTotal() {
        this.totalAmount = items.stream()
                .map(OrderItem::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.updatedAt = LocalDateTime.now();
    }

    private String defaultReason(String reason, String fallback) {
        return reason == null || reason.isBlank() ? fallback : reason;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getUserId() {
        return userId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public List<OrderEvent> getEvents() {
        return Collections.unmodifiableList(events);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
