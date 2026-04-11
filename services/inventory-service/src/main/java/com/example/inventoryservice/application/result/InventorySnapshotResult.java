package com.example.inventoryservice.application.result;

import com.example.inventoryservice.domain.model.InventoryStatus;

import java.time.LocalDateTime;

public record InventorySnapshotResult(
    String productId,
    Long availableStock,
    Long reservedStock,
    Long totalStock,
    boolean active,
    InventoryStatus status,
    LocalDateTime updatedAt
) {
}
