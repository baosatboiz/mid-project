package com.example.inventoryservice.dto.response;

import com.example.inventoryservice.model.InventoryHistorySource;
import com.example.inventoryservice.model.InventoryHistoryType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryHistoryEntryDto {
    private UUID historyId;
    private String productId;
    private String orderId;
    private InventoryHistoryType eventType;
    private Long quantity;
    private Long availableBefore;
    private Long availableAfter;
    private Long reservedBefore;
    private Long reservedAfter;
    private Long totalAfter;
    private InventoryHistorySource source;
    private String referenceCode;
    private String note;
    private String actor;
    private String idempotencyKey;
    private LocalDateTime createdAt;
}
