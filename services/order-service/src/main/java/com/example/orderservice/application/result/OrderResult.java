package com.example.orderservice.application.result;

import com.example.orderservice.domain.model.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResult(
        String orderId,
        String userId,
        OrderStatus status,
        BigDecimal totalAmount,
        List<OrderItemResult> items,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
