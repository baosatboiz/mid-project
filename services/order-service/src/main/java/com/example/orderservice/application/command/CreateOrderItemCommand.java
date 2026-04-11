package com.example.orderservice.application.command;

import java.math.BigDecimal;

public record CreateOrderItemCommand(
        String productId,
        Integer quantity,
        BigDecimal price
) {
}
