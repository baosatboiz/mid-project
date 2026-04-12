package com.example.inventoryservice.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public record InventoryHistory(
    UUID historyId,
    String productId,
    InventoryHistoryEventType eventType,
    long delta,
    String source,
    String idempotencyKey,
    LocalDateTime createdAt
) {
    public static InventoryHistory record(
        String productId,
        InventoryHistoryEventType eventType,
        long delta,
        String source,
        String idempotencyKey,
        LocalDateTime createdAt
    ) {
        return new InventoryHistory(null, productId, eventType, delta, source, idempotencyKey, createdAt);
    }
}
