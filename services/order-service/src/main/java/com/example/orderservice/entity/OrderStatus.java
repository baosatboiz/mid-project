package com.example.orderservice.entity;

public enum OrderStatus {
    PENDING,
    INVENTORY_RESERVED,
    WAITING_PAYMENT,
    CONFIRMED,
    PAYMENT_FAILED,
    CANCELLED_BY_INVENTORY,
    CANCELLED_BY_USER
}
