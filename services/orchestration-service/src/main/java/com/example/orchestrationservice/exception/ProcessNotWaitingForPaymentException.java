package com.example.orchestrationservice.exception;

public class ProcessNotWaitingForPaymentException extends RuntimeException {

    public ProcessNotWaitingForPaymentException(String orderId) {
        super("Checkout process is not waiting for payment result for order " + orderId);
    }
}
