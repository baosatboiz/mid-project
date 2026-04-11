package com.example.inventoryservice.application.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StockInCommand(
    @NotBlank String productId,
    @NotNull @Min(1) Long quantity,
    String referenceCode,
    String note,
    @NotBlank String performedBy
) {
}
