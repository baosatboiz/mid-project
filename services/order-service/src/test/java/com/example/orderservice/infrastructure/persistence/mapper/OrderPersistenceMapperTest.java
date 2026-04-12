package com.example.orderservice.infrastructure.persistence.mapper;

import com.example.orderservice.domain.model.Order;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderPersistenceMapperTest {

    private final OrderPersistenceMapper mapper = new OrderPersistenceMapper();

    @Test
    void shouldMapDomainToJpaAndBack() {
        Order order = Order.create("user-1");
        order.addItem("P01", 2, BigDecimal.TEN);

        var jpaEntity = mapper.toJpaEntity(order);
        var restored = mapper.toDomain(jpaEntity);

        assertEquals(order.getUserId(), restored.getUserId());
        assertEquals(order.getStatus(), restored.getStatus());
        assertEquals(order.getTotalAmount(), restored.getTotalAmount());
        assertEquals(1, restored.getItems().size());
        assertEquals("P01", restored.getItems().get(0).productId());
    }
}
