package com.example.inventoryservice.application.result;

public record ReservationItemResult(
    String productId,
    Long quantity
) {
}
