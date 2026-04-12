package com.example.paymentservice.domain.exception;

/**
 * Ném ra khi cố gắng thực hiện thao tác không hợp lệ trên trạng thái payment hiện tại.
 * Ví dụ: markSucceeded() trên payment đã SUCCEEDED hoặc FAILED.
 */
public class InvalidPaymentStateException extends RuntimeException {

    public InvalidPaymentStateException(String message) {
        super(message);
    }
}
