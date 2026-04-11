package com.example.inventoryservice.application.command;

public record ConfirmReservationCommand(
    String idempotencyKey,
    String orderId
) {
}
