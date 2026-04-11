package com.example.orderservice.application.command;

import java.util.List;

public record CreateOrderCommand(
        String userId,
        List<CreateOrderItemCommand> items
) {
}
