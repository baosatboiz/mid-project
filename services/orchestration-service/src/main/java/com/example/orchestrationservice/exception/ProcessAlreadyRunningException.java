package com.example.orchestrationservice.exception;

public class ProcessAlreadyRunningException extends RuntimeException {

    public ProcessAlreadyRunningException(String orderId) {
        super("More than one active process is running for order " + orderId);
    }
}
