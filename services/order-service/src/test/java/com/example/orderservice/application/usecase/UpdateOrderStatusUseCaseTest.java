package com.example.orderservice.application.usecase;

import com.example.orderservice.application.command.UpdateOrderStatusCommand;
import com.example.orderservice.application.exception.ApplicationError;
import com.example.orderservice.application.exception.ApplicationException;
import com.example.orderservice.application.mapper.OrderApplicationMapper;
import com.example.orderservice.domain.model.Order;
import com.example.orderservice.domain.model.OrderStatus;
import com.example.orderservice.domain.repository.OrderRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdateOrderStatusUseCaseTest {

    @Mock
    private OrderRepository orderRepository;

    private UpdateOrderStatusUseCase updateOrderStatusUseCase;

    @BeforeEach
    void setUp() {
        updateOrderStatusUseCase = new UpdateOrderStatusUseCase(orderRepository, new OrderApplicationMapper());
    }

    @Test
    void shouldFailWhenOrderNotFound() {
        when(orderRepository.findById("missing")).thenReturn(Optional.empty());

        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                updateOrderStatusUseCase.execute("missing", new UpdateOrderStatusCommand(OrderStatus.CANCELLED, "not found"))
        );

        assertEquals(ApplicationError.ORDER_NOT_FOUND, exception.getError());
    }

    @Test
    void shouldRejectInvalidTransition() {
        Order order = Order.create("user-1");
        order.markWaitingPayment("waiting");
        order.confirm("done");

        when(orderRepository.findById("order-1")).thenReturn(Optional.of(order));

        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                updateOrderStatusUseCase.execute("order-1", new UpdateOrderStatusCommand(OrderStatus.CANCELLED, "late cancel"))
        );

        assertEquals(ApplicationError.INVALID_ORDER_STATE, exception.getError());
    }
}
