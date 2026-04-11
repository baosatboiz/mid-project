package com.example.inventoryservice.interfaces.rest.exception;

import com.example.inventoryservice.application.exception.ApplicationError;
import org.springframework.http.HttpStatus;

public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(9999, "Uncategorized error", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_REQUEST(4000, "Invalid request", HttpStatus.BAD_REQUEST),
    INVENTORY_NOT_FOUND(4040, "Inventory item not found for products {0}", HttpStatus.NOT_FOUND),
    INSUFFICIENT_STOCK(4001, "Insufficient stock for products {0}", HttpStatus.CONFLICT),
    RESERVATION_NOT_FOUND(4041, "Reservation not found for order {0}", HttpStatus.NOT_FOUND),
    INVALID_RESERVATION_STATUS(4002, "Invalid reservation status: {0}", HttpStatus.CONFLICT),
    IDEMPOTENCY_KEY_REQUIRED(4003, "Idempotency-Key header is required", HttpStatus.BAD_REQUEST);

    private final int code;
    private final String message;
    private final HttpStatus status;

    ErrorCode(int code, String message, HttpStatus status) {
        this.code = code;
        this.message = message;
        this.status = status;
    }

    public static ErrorCode from(ApplicationError error) {
        return switch (error) {
            case INVALID_REQUEST -> INVALID_REQUEST;
            case INVENTORY_NOT_FOUND -> INVENTORY_NOT_FOUND;
            case INSUFFICIENT_STOCK -> INSUFFICIENT_STOCK;
            case RESERVATION_NOT_FOUND -> RESERVATION_NOT_FOUND;
            case INVALID_RESERVATION_STATUS -> INVALID_RESERVATION_STATUS;
            case IDEMPOTENCY_KEY_REQUIRED -> IDEMPOTENCY_KEY_REQUIRED;
        };
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
