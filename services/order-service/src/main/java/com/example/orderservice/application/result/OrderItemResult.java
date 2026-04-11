package com.example.orderservice.application.result;

import java.math.BigDecimal;

public record OrderItemResult(
        Long id,
        String productId,
        Integer quantity,
        BigDecimal price
) {
}
