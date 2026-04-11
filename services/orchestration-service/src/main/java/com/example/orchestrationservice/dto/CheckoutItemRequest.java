package com.example.orchestrationservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CheckoutItemRequest(
    @NotBlank(message = "productId is required")
    String productId,

    @NotNull(message = "quantity is required")
    @Positive(message = "quantity must be greater than 0")
    Integer quantity,

    @NotNull(message = "price is required")
    @Positive(message = "price must be greater than 0")
    BigDecimal price
) {
}
