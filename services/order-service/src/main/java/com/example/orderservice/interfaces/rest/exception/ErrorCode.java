package com.example.orderservice.interfaces.rest.exception;

import com.example.orderservice.application.exception.ApplicationError;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(9999, "Uncategorized error", HttpStatus.INTERNAL_SERVER_ERROR),
    ORDER_NOT_FOUND(1001, "Order not found", HttpStatus.NOT_FOUND),
    INVALID_ORDER_STATE(1005, "Invalid order state for this operation", HttpStatus.BAD_REQUEST),
    MISSING_REQUIRED_FIELD(1006, "Missing required field", HttpStatus.BAD_REQUEST),
    SAGA_START_FAILED(1007, "Failed to start checkout saga", HttpStatus.INTERNAL_SERVER_ERROR),
    UNAUTHORIZED(1008, "Unauthorized", HttpStatus.UNAUTHORIZED),
    FORBIDDEN(1009, "Forbidden", HttpStatus.FORBIDDEN);

    private final int code;
    private final String message;
    private final HttpStatusCode statusCode;

    ErrorCode(int code, String message, HttpStatusCode statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }

    public static ErrorCode from(ApplicationError applicationError) {
        return switch (applicationError) {
            case ORDER_NOT_FOUND -> ORDER_NOT_FOUND;
            case INVALID_ORDER_STATE -> INVALID_ORDER_STATE;
            case MISSING_REQUIRED_FIELD -> MISSING_REQUIRED_FIELD;
            case SAGA_START_FAILED -> SAGA_START_FAILED;
            case UNAUTHORIZED -> UNAUTHORIZED;
            case FORBIDDEN -> FORBIDDEN;
        };
    }
}
