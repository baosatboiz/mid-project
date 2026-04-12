package com.example.inventoryservice.application.exception;

public class ApplicationException extends RuntimeException {

    private final ApplicationError error;
    private final Object detail;

    public ApplicationException(ApplicationError error) {
        this(error, null);
    }

    public ApplicationException(ApplicationError error, Object detail) {
        super(error.name());
        this.error = error;
        this.detail = detail;
    }

    public ApplicationError getError() {
        return error;
    }

    public Object getDetail() {
        return detail;
    }
}
