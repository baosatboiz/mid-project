package com.example.orderservice.domain.model;

import java.math.BigDecimal;

public record OrderItem(
        Long id,
        String productId,
        Integer quantity,
        BigDecimal price
) {

    public static OrderItem create(String productId, Integer quantity, BigDecimal price) {
        return new OrderItem(null, productId, quantity, price);
    }

    public BigDecimal subtotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}
