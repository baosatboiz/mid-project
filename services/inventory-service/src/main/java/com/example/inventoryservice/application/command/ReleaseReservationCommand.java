package com.example.inventoryservice.application.command;

public record ReleaseReservationCommand(
    String idempotencyKey,
    String orderId,
    String reason
) {
}
