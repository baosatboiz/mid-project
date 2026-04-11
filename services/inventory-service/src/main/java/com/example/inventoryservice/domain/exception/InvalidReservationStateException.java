package com.example.inventoryservice.domain.exception;

public class InvalidReservationStateException extends RuntimeException {

    public InvalidReservationStateException(String orderId, String status) {
        super("Invalid reservation status for order " + orderId + ": " + status);
    }
}
