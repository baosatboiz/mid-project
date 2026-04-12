package com.example.orderservice.application.exception;

public enum ApplicationError {
    ORDER_NOT_FOUND("Order not found"),
    MISSING_REQUIRED_FIELD("Missing required field"),
    INVALID_ORDER_STATE("Invalid order state for this operation"),
    SAGA_START_FAILED("Failed to start checkout saga"),
    UNAUTHORIZED("Unauthorized"),
    FORBIDDEN("Forbidden");

    private final String message;

    ApplicationError(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
