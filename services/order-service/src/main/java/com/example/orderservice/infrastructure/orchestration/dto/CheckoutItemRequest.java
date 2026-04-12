package com.example.orderservice.infrastructure.orchestration.dto;

import java.math.BigDecimal;

public record CheckoutItemRequest(
        String productId,
        Integer quantity,
        BigDecimal price
) {
}
