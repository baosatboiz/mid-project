package com.example.application.exception;

import com.example.application.dto.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResponse<Object>> handleAppException(AppException ex) {
        int code = ex.getCode();
        HttpStatus status = mapInternalCodeToHttpStatus(code);

        return ResponseEntity
            .status(status)
            .body(
                ApiResponse.<Object>builder()
                    .code(code)
                    .message(ex.getMessage())
                    .result(null)
                    .build()
            );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleUnexpected(Exception ex) {
        log.error("Unhandled exception", ex);

        // Avoid leaking stack traces to clients; internal code follows spec.
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(
                ApiResponse.<Object>builder()
                    .code(5000)
                    .message("Internal server error")
                    .result(null)
                    .build()
            );
    }

    private HttpStatus mapInternalCodeToHttpStatus(int code) {
        return switch (code) {
            case 1000 -> HttpStatus.OK;
            case 4001 -> HttpStatus.CONFLICT;
            case 4002 -> HttpStatus.UNAUTHORIZED;
            case 4003 -> HttpStatus.UNAUTHORIZED;
            case 4004 -> HttpStatus.UNAUTHORIZED;
            case 4031 -> HttpStatus.FORBIDDEN;
            case 5000 -> HttpStatus.INTERNAL_SERVER_ERROR;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }
}

