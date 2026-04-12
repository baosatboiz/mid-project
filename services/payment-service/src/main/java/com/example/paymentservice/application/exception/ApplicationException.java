package com.example.paymentservice.application.exception;

public class ApplicationException extends RuntimeException {

    private final ApplicationError error;

    public ApplicationException(ApplicationError error) {
        super(error.getMessage());
        this.error = error;
    }

    public ApplicationException(ApplicationError error, Throwable cause) {
        super(error.getMessage(), cause);
        this.error = error;
    }

    public ApplicationError getError() {
        return error;
    }
}
