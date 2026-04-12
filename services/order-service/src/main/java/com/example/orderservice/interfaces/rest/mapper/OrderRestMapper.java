package com.example.orderservice.interfaces.rest.mapper;

import com.example.orderservice.application.command.CreateOrderCommand;
import com.example.orderservice.application.command.CreateOrderItemCommand;
import com.example.orderservice.application.command.UpdateOrderStatusCommand;
import com.example.orderservice.application.result.OrderResult;
import com.example.orderservice.interfaces.rest.dto.OrderCreateRequest;
import com.example.orderservice.interfaces.rest.dto.OrderItemResponse;
import com.example.orderservice.interfaces.rest.dto.OrderResponse;
import com.example.orderservice.interfaces.rest.dto.StatusUpdateRequest;
import org.springframework.stereotype.Component;

@Component
public class OrderRestMapper {

    public CreateOrderCommand toCommand(String userId, OrderCreateRequest request) {
        return new CreateOrderCommand(
                userId,
                request.items().stream()
                        .map(item -> new CreateOrderItemCommand(item.productId(), item.quantity(), item.price()))
                        .toList()
        );
    }

    public UpdateOrderStatusCommand toCommand(StatusUpdateRequest request) {
        return new UpdateOrderStatusCommand(request.status(), request.reason());
    }

    public OrderResponse toResponse(OrderResult result) {
        return new OrderResponse(
                result.orderId(),
                result.userId(),
                result.status(),
                result.totalAmount(),
                result.items().stream()
                        .map(item -> new OrderItemResponse(item.id(), item.productId(), item.quantity(), item.price()))
                        .toList(),
                result.createdAt(),
                result.updatedAt()
        );
    }
}
