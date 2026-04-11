package com.example.orderservice.infrastructure.persistence.mapper;

import com.example.orderservice.domain.model.Order;
import com.example.orderservice.domain.model.OrderEvent;
import com.example.orderservice.domain.model.OrderItem;
import com.example.orderservice.infrastructure.persistence.entity.OrderEventJpaEntity;
import com.example.orderservice.infrastructure.persistence.entity.OrderItemJpaEntity;
import com.example.orderservice.infrastructure.persistence.entity.OrderJpaEntity;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class OrderPersistenceMapper {

    public Order toDomain(OrderJpaEntity entity) {
        List<OrderItem> items = entity.getItems() == null
                ? List.of()
                : entity.getItems().stream()
                .map(item -> new OrderItem(item.getId(), item.getProductId(), item.getQuantity(), item.getPrice()))
                .toList();

        List<OrderEvent> events = entity.getEvents() == null
                ? List.of()
                : entity.getEvents().stream()
                .map(event -> new OrderEvent(event.getId(), event.getEventType(), event.getDescription(), event.getCreatedAt()))
                .toList();

        return Order.reconstitute(
                entity.getOrderId(),
                entity.getUserId(),
                entity.getStatus(),
                entity.getTotalAmount(),
                items,
                events,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public OrderJpaEntity toJpaEntity(Order order) {
        OrderJpaEntity entity = OrderJpaEntity.builder()
                .orderId(order.getOrderId())
                .userId(order.getUserId())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();

        List<OrderItemJpaEntity> itemEntities = new ArrayList<>();
        for (OrderItem item : order.getItems()) {
            itemEntities.add(OrderItemJpaEntity.builder()
                    .id(item.id())
                    .order(entity)
                    .productId(item.productId())
                    .quantity(item.quantity())
                    .price(item.price())
                    .build());
        }
        entity.setItems(itemEntities);

        List<OrderEventJpaEntity> eventEntities = new ArrayList<>();
        for (OrderEvent event : order.getEvents()) {
            eventEntities.add(OrderEventJpaEntity.builder()
                    .id(event.id())
                    .order(entity)
                    .eventType(event.eventType())
                    .description(event.description())
                    .createdAt(event.createdAt())
                    .build());
        }
        entity.setEvents(eventEntities);

        return entity;
    }
}
