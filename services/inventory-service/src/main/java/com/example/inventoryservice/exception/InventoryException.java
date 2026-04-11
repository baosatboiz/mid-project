package com.example.inventoryservice.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class InventoryException extends RuntimeException {

    private final int code;
    private final HttpStatus status;

    public InventoryException(int code, HttpStatus status, String message) {
        super(message);
        this.code = code;
        this.status = status;
    }
}
