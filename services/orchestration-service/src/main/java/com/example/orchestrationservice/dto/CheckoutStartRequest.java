package com.example.orchestrationservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

public record CheckoutStartRequest(
    @NotBlank(message = "orderId is required")
    String orderId,

    @NotBlank(message = "userId is required")
    String userId,

    @NotNull(message = "totalAmount is required")
    @Positive(message = "totalAmount must be greater than 0")
    BigDecimal totalAmount,

    @Valid
    @NotEmpty(message = "items must not be empty")
    List<CheckoutItemRequest> items
) {
}
