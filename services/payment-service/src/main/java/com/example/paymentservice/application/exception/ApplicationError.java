package com.example.paymentservice.application.exception;

public enum ApplicationError {
    PAYMENT_NOT_FOUND("Payment not found"),
    MISSING_REQUIRED_FIELD("Missing required field"),
    INVALID_PAYMENT_STATE("Invalid payment state for this operation"),
    CORRELATION_FAILED("Failed to correlate payment result to orchestration");

    private final String message;

    ApplicationError(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
