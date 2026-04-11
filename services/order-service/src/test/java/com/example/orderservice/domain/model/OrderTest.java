package com.example.orderservice.domain.model;

import com.example.orderservice.domain.exception.InvalidOrderStateException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderTest {

    @Test
    void shouldCalculateTotalAndAddOrderCreatedEvent() {
        Order order = Order.create("user-1");

        order.addItem("P01", 2, BigDecimal.valueOf(10));
        order.addItem("P02", 1, BigDecimal.valueOf(5));

        assertEquals(BigDecimal.valueOf(25), order.getTotalAmount());
        assertEquals("OrderCreated", order.getEvents().get(0).eventType());
    }

    @Test
    void shouldAllowValidTransitions() {
        Order order = Order.create("user-1");

        order.markWaitingPayment("waiting");
        order.confirm("confirmed");

        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
        assertEquals("OrderConfirmed", order.getEvents().get(order.getEvents().size() - 1).eventType());
    }

    @Test
    void shouldRejectInvalidTransition() {
        Order order = Order.create("user-1");
        order.markWaitingPayment("waiting");
        order.confirm("confirmed");

        assertThrows(InvalidOrderStateException.class, () -> order.cancel("should fail"));
    }

    @Test
    void shouldCancelOrderFromPending() {
        Order order = Order.create("user-1");

        order.cancel("inventory failed");

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertEquals("OrderCancelled", order.getEvents().get(order.getEvents().size() - 1).eventType());
    }
}
