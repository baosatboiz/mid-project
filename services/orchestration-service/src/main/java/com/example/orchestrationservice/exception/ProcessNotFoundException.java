package com.example.orchestrationservice.exception;

public class ProcessNotFoundException extends RuntimeException {

    public ProcessNotFoundException(String orderId) {
        super("No active checkout process found for order " + orderId);
    }
}
