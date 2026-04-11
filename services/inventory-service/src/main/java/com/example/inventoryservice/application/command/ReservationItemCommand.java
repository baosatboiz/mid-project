package com.example.inventoryservice.application.command;

public record ReservationItemCommand(
    String productId,
    Long quantity
) {
}
