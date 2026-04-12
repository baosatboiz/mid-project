package com.example.inventoryservice.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public record InventoryReservationItem(
    UUID reservationItemId,
    String productId,
    long quantity,
    LocalDateTime createdAt
) {
    public static InventoryReservationItem create(String productId, long quantity) {
        return new InventoryReservationItem(null, productId, quantity, null);
    }
}
