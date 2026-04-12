package com.example.application.interfaces.rest;

import com.example.application.application.dto.ApiResponse;
import com.example.application.application.exception.AppException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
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

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidationException(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
            .findFirst()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .orElse("Invalid request payload");

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(
                ApiResponse.<Object>builder()
                    .code(4000)
                    .message(message)
                    .result(null)
                    .build()
            );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        if (isUniqueUserConflict(ex)) {
            return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(
                    ApiResponse.<Object>builder()
                        .code(4001)
                        .message("Username/email already exists")
                        .result(null)
                        .build()
                );
        }

        log.error("Unhandled data integrity violation", ex);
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

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleUnexpected(Exception ex) {
        log.error("Unhandled exception", ex);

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
            case 4000 -> HttpStatus.BAD_REQUEST;
            case 4001 -> HttpStatus.CONFLICT;
            case 4002 -> HttpStatus.UNAUTHORIZED;
            case 4004 -> HttpStatus.UNAUTHORIZED;
            case 4031 -> HttpStatus.FORBIDDEN;
            case 5000 -> HttpStatus.INTERNAL_SERVER_ERROR;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }

    private boolean isUniqueUserConflict(DataIntegrityViolationException ex) {
        Throwable current = ex;
        while (current != null) {
            String message = current.getMessage();
            if (message != null) {
                String lower = message.toLowerCase();
                if (lower.contains("duplicate key value")
                    || lower.contains("users_username_key")
                    || lower.contains("users_email_key")) {
                    return true;
                }
            }
            current = current.getCause();
        }
        return false;
    }
}
