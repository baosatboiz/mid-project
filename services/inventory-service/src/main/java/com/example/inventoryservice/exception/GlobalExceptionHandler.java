package com.example.inventoryservice.exception;

import com.example.inventoryservice.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.text.MessageFormat;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResponse<Object>> handleAppException(AppException ex) {
        ErrorCode errorCode = ex.getErrorCode();
        String message = errorCode.getMessage();

        if (ex.getDetail() != null) {
            try {
                message = MessageFormat.format(message, ex.getDetail());
            } catch (Exception e) {
                log.warn("Failed to format error message: {}", message);
            }
        }

        return ResponseEntity.status(errorCode.getStatusCode()).body(
            ApiResponse.builder()
                .code(errorCode.getCode())
                .message(message)
                .result(null)
                .build()
        );
    }

    @ExceptionHandler(org.springframework.web.bind.MissingRequestHeaderException.class)
    public ResponseEntity<ApiResponse<Object>> handleMissingHeaderException(org.springframework.web.bind.MissingRequestHeaderException ex) {
        return ResponseEntity.badRequest().body(
            ApiResponse.builder()
                .code(ErrorCode.IDEMPOTENCY_KEY_REQUIRED.getCode())
                .message("Missing required header: " + ex.getHeaderName())
                .result(null)
                .build()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidationException(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(DefaultMessageSourceResolvable::getDefaultMessage)
            .collect(Collectors.joining("; "));

        return ResponseEntity.badRequest().body(
            ApiResponse.builder()
                .code(4000)
                .message(message.isBlank() ? "Invalid request" : message)
                .result(null)
                .build()
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalArgumentException(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(
            ApiResponse.builder()
                .code(4000)
                .message(ex.getMessage())
                .result(null)
                .build()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleUnexpected(Exception ex) {
        log.error("Unhandled exception", ex);
        return ResponseEntity.status(ErrorCode.UNCATEGORIZED_EXCEPTION.getStatusCode()).body(
            ApiResponse.builder()
                .code(ErrorCode.UNCATEGORIZED_EXCEPTION.getCode())
                .message(ErrorCode.UNCATEGORIZED_EXCEPTION.getMessage())
                .result(null)
                .build()
        );
    }
}
