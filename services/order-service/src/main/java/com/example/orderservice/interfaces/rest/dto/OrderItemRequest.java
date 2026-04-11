package com.example.orderservice.interfaces.rest.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record OrderItemRequest(
        @NotBlank String productId,
        @NotNull @Positive Integer quantity,
        @NotNull @DecimalMin("0.01") BigDecimal price
) {
}
