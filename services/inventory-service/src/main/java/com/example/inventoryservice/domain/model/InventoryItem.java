package com.example.inventoryservice.domain.model;

import com.example.inventoryservice.domain.exception.InsufficientStockException;

import java.time.LocalDateTime;

public class InventoryItem {

    private final String productId;
    private long availableStock;
    private long reservedStock;
    private final boolean active;
    private final Long version;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    private InventoryItem(
        String productId,
        long availableStock,
        long reservedStock,
        boolean active,
        Long version,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {
        this.productId = productId;
        this.availableStock = availableStock;
        this.reservedStock = reservedStock;
        this.active = active;
        this.version = version;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static InventoryItem reconstitute(
        String productId,
        long availableStock,
        long reservedStock,
        boolean active,
        Long version,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {
        return new InventoryItem(productId, availableStock, reservedStock, active, version, createdAt, updatedAt);
    }

    public static InventoryItem create(String productId) {
        LocalDateTime now = LocalDateTime.now();
        return new InventoryItem(productId, 0, 0, true, null, now, now);
    }

    public void reserve(long quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be greater than 0");
        }
        if (!active || availableStock < quantity) {
            throw new InsufficientStockException(productId);
        }

        availableStock -= quantity;
        reservedStock += quantity;
    }

    public void confirm(long quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be greater than 0");
        }
        if (reservedStock < quantity) {
            throw new IllegalStateException("Reserved stock is lower than confirmation quantity");
        }

        reservedStock -= quantity;
    }

    public void release(long quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be greater than 0");
        }
        if (reservedStock < quantity) {
            throw new IllegalStateException("Reserved stock is lower than release quantity");
        }

        reservedStock -= quantity;
        availableStock += quantity;
    }

    public void stockIn(long quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be greater than 0");
        }
        if (!active) {
            throw new IllegalStateException("Cannot stock in to inactive product");
        }
        availableStock += quantity;
    }

    public long totalStock() {
        return availableStock + reservedStock;
    }

    public InventoryStatus status() {
        if (!active) {
            return InventoryStatus.INACTIVE;
        }
        return availableStock > 0 ? InventoryStatus.IN_STOCK : InventoryStatus.OUT_OF_STOCK;
    }

    public String getProductId() {
        return productId;
    }

    public long getAvailableStock() {
        return availableStock;
    }

    public long getReservedStock() {
        return reservedStock;
    }

    public boolean isActive() {
        return active;
    }

    public Long getVersion() {
        return version;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
