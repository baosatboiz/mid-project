package com.example.workflowworker.exception;

public class TechnicalTaskException extends RuntimeException {

    public TechnicalTaskException(String message) {
        super(message);
    }

    public TechnicalTaskException(String message, Throwable cause) {
        super(message, cause);
    }
}
