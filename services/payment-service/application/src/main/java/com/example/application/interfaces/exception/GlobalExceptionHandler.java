package com.example.application.interfaces.exception;

import com.example.application.application.dto.ApiResponse;
import com.example.application.domain.exception.AppException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResponse<Object>> handleAppException(AppException ex) {
        return ResponseEntity.status(mapStatus(ex.getCode())).body(
            ApiResponse.builder()
                .code(ex.getCode())
                .message(ex.getMessage())
                .result(null)
                .build()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidation(MethodArgumentNotValidException ex) {
        FieldError fieldError = ex.getBindingResult().getFieldError();
        String message = fieldError == null ? "Invalid request" : fieldError.getField() + " is invalid";
        return ResponseEntity.badRequest().body(
            ApiResponse.builder()
                .code(7002)
                .message(message)
                .result(null)
                .build()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleUnexpected(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
            ApiResponse.builder()
                .code(5000)
                .message("Internal server error")
                .result(null)
                .build()
        );
    }

    private HttpStatus mapStatus(int code) {
        return switch (code) {
            case 7001 -> HttpStatus.NOT_FOUND;
            case 7002 -> HttpStatus.BAD_REQUEST;
            case 7003 -> HttpStatus.CONFLICT;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }
}
