package com.example.orderservice.entity;

public enum OrderStatus {
    PENDING,
    STOCK_RESERVED,
    PAID,
    CONFIRMED,
    CANCELLED_BY_USER,
    CANCELLED_BY_INVENTORY,
    CANCELLED_BY_PAYMENT,
    COMPENSATED
}
