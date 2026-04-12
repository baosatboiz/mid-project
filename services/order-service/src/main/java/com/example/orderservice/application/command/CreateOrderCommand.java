package com.example.orderservice.application.command;

import java.util.List;

public record CreateOrderCommand(
        List<CreateOrderItemCommand> items
) {
}
