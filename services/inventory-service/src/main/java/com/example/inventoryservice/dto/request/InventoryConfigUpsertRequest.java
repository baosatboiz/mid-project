package com.example.inventoryservice.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InventoryConfigUpsertRequest {

    @NotNull(message = "lowStockThreshold is required")
    @Min(value = 0, message = "lowStockThreshold must be greater than or equal to 0")
    private Long lowStockThreshold;

    @NotBlank(message = "warehouseCode is required")
    private String warehouseCode;

    private String warehouseName;

    @JsonProperty("isActive")
    @NotNull(message = "isActive is required")
    private Boolean isActive;
}
