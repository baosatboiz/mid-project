package com.example.inventoryservice.entity;

import com.example.inventoryservice.model.InventoryStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "inventory_item")
public class InventoryItem {

    @Id
    @Column(name = "product_id", nullable = false, length = 64)
    private String productId;

    @Column(name = "available_stock", nullable = false)
    private Long availableStock;

    @Column(name = "reserved_stock", nullable = false)
    private Long reservedStock;

    @Column(name = "low_stock_threshold", nullable = false)
    private Long lowStockThreshold;

    @Column(name = "warehouse_code", nullable = false, length = 50)
    private String warehouseCode;

    @Column(name = "warehouse_name", length = 255)
    private String warehouseName;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public long getTotalStock() {
        return getSafeValue(availableStock) + getSafeValue(reservedStock);
    }

    public boolean isLowStock() {
        return active && getSafeValue(availableStock) <= getSafeValue(lowStockThreshold);
    }

    public InventoryStatus getStatus() {
        if (!active) {
            return InventoryStatus.INACTIVE;
        }
        if (getSafeValue(availableStock) == 0L) {
            return InventoryStatus.OUT_OF_STOCK;
        }
        if (isLowStock()) {
            return InventoryStatus.LOW_STOCK;
        }
        return InventoryStatus.IN_STOCK;
    }

    public static InventoryItem newConfig(String productId, Long lowStockThreshold, String warehouseCode,
                                          String warehouseName, boolean active) {
        return InventoryItem.builder()
            .productId(productId)
            .availableStock(0L)
            .reservedStock(0L)
            .lowStockThreshold(lowStockThreshold)
            .warehouseCode(warehouseCode)
            .warehouseName(warehouseName)
            .active(active)
            .build();
    }

    private long getSafeValue(Long value) {
        return value == null ? 0L : value;
    }
}
