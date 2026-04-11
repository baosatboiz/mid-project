package com.example.orderservice.application.command;

import com.example.orderservice.domain.model.OrderStatus;

public record UpdateOrderStatusCommand(
        OrderStatus status,
        String reason
) {
}
