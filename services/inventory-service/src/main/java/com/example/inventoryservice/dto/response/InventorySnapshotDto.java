package com.example.inventoryservice.dto.response;

import com.example.inventoryservice.model.InventoryStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventorySnapshotDto {
    private String productId;
    private Long availableStock;
    private Long reservedStock;
    private Long totalStock;
    private Long lowStockThreshold;
    private String warehouseCode;
    private String warehouseName;
    @JsonProperty("isActive")
    private boolean isActive;
    private InventoryStatus status;
    @JsonProperty("isLowStock")
    private boolean isLowStock;
    private LocalDateTime updatedAt;
}
