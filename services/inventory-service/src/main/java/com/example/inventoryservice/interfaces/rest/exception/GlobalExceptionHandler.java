package com.example.inventoryservice.interfaces.rest.exception;

import com.example.inventoryservice.application.exception.ApplicationException;
import com.example.inventoryservice.interfaces.rest.dto.ApiResponse;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.text.MessageFormat;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<ApiResponse<Object>> handleApplicationException(ApplicationException exception) {
        ErrorCode errorCode = ErrorCode.from(exception.getError());
        String message = errorCode.getMessage();

        if (exception.getDetail() != null) {
            message = MessageFormat.format(message, exception.getDetail());
        }

        ApiResponse<Object> response = new ApiResponse<>();
        response.setCode(errorCode.getCode());
        response.setMessage(message);
        response.setResult(null);
        return ResponseEntity.status(errorCode.getStatus()).body(response);
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ApiResponse<Object>> handleMissingHeader(MissingRequestHeaderException exception) {
        ApiResponse<Object> response = new ApiResponse<>();
        response.setCode(ErrorCode.IDEMPOTENCY_KEY_REQUIRED.getCode());
        response.setMessage("Missing required header: " + exception.getHeaderName());
        response.setResult(null);
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidation(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(DefaultMessageSourceResolvable::getDefaultMessage)
            .collect(Collectors.joining("; "));

        ApiResponse<Object> response = new ApiResponse<>();
        response.setCode(ErrorCode.INVALID_REQUEST.getCode());
        response.setMessage(message.isBlank() ? ErrorCode.INVALID_REQUEST.getMessage() : message);
        response.setResult(null);
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalArgument(IllegalArgumentException exception) {
        ApiResponse<Object> response = new ApiResponse<>();
        response.setCode(ErrorCode.INVALID_REQUEST.getCode());
        response.setMessage(exception.getMessage());
        response.setResult(null);
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleUnexpected(Exception exception) {
        log.error("Uncategorized exception occurred", exception);
        ApiResponse<Object> response = new ApiResponse<>();
        response.setCode(ErrorCode.UNCATEGORIZED_EXCEPTION.getCode());
        response.setMessage(ErrorCode.UNCATEGORIZED_EXCEPTION.getMessage());
        response.setResult(null);
        return ResponseEntity.status(ErrorCode.UNCATEGORIZED_EXCEPTION.getStatus()).body(response);
    }
}
