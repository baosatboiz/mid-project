package com.example.orderservice.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(9999, "Uncategorized error", HttpStatus.INTERNAL_SERVER_ERROR),
    ORDER_NOT_FOUND(1001, "Order not found", HttpStatus.NOT_FOUND),
    INVALID_KEY(1002, "Invalid key", HttpStatus.BAD_REQUEST),
    ORDER_ALREADY_CANCELLED(1003, "Order already cancelled", HttpStatus.BAD_REQUEST),
    ORDER_ALREADY_CONFIRMED(1004, "Order already confirmed", HttpStatus.BAD_REQUEST),
    INVALID_ORDER_STATE(1005, "Invalid order state for this operation", HttpStatus.BAD_REQUEST),
    MISSING_REQUIRED_FIELD(1006, "Missing required field", HttpStatus.BAD_REQUEST),
    ;

    ErrorCode(int code, String message, HttpStatusCode statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }

    private final int code;
    private final String message;
    private final HttpStatusCode statusCode;
}
