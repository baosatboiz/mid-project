package com.example.orderservice.application.port;

import java.math.BigDecimal;

public record CheckoutItemPayload(
        String productId,
        Integer quantity,
        BigDecimal price
) {
}
