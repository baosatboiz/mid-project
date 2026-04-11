package com.example.orderservice.application.mapper;

import com.example.orderservice.application.result.OrderItemResult;
import com.example.orderservice.application.result.OrderResult;
import com.example.orderservice.domain.model.Order;
import org.springframework.stereotype.Component;

@Component
public class OrderApplicationMapper {

    public OrderResult toResult(Order order) {
        return new OrderResult(
                order.getOrderId(),
                order.getUserId(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getItems().stream()
                        .map(item -> new OrderItemResult(item.id(), item.productId(), item.quantity(), item.price()))
                        .toList(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}
