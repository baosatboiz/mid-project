package com.example.orderservice.application.port;

import java.math.BigDecimal;
import java.util.List;

public record CheckoutStartPayload(
        String orderId,
        String userId,
        BigDecimal totalAmount,
        List<CheckoutItemPayload> items
) {
}
