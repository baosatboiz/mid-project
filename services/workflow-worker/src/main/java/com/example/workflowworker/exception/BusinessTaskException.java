package com.example.workflowworker.exception;

public class BusinessTaskException extends RuntimeException {

    private final String errorCode;

    public BusinessTaskException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
