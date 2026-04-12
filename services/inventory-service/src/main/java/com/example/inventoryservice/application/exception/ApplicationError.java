package com.example.inventoryservice.application.exception;

public enum ApplicationError {
    INVALID_REQUEST,
    INVENTORY_NOT_FOUND,
    INSUFFICIENT_STOCK,
    RESERVATION_NOT_FOUND,
    INVALID_RESERVATION_STATUS,
    IDEMPOTENCY_KEY_REQUIRED
}
