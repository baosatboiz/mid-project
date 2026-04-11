package com.example.orderservice.interfaces.rest.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long id,
        String productId,
        Integer quantity,
        BigDecimal price
) {
}
