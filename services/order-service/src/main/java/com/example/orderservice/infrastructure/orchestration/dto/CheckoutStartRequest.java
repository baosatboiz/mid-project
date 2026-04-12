package com.example.orderservice.infrastructure.orchestration.dto;

import java.math.BigDecimal;
import java.util.List;

public record CheckoutStartRequest(
        String orderId,
        String userId,
        BigDecimal totalAmount,
        List<CheckoutItemRequest> items
) {
}
