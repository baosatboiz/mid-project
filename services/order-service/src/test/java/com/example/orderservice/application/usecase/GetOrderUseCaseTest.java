package com.example.orderservice.application.usecase;

import com.example.orderservice.application.auth.AuthenticatedUserContext;
import com.example.orderservice.application.exception.ApplicationError;
import com.example.orderservice.application.exception.ApplicationException;
import com.example.orderservice.application.mapper.OrderApplicationMapper;
import com.example.orderservice.domain.model.Order;
import com.example.orderservice.domain.model.OrderStatus;
import com.example.orderservice.domain.repository.OrderRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetOrderUseCaseTest {

    @Mock
    private OrderRepository orderRepository;

    private GetOrderUseCase getOrderUseCase;

    @BeforeEach
    void setUp() {
        getOrderUseCase = new GetOrderUseCase(orderRepository, new OrderApplicationMapper());
    }

    @Test
    void shouldFailWhenOrderNotFound() {
        when(orderRepository.findById("missing")).thenReturn(Optional.empty());

        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                getOrderUseCase.execute("missing", new AuthenticatedUserContext("user-1", Set.of("CUSTOMER")))
        );

        assertEquals(ApplicationError.ORDER_NOT_FOUND, exception.getError());
    }

    @Test
    void shouldRejectOrderOwnedByDifferentUser() {
        when(orderRepository.findById("order-1")).thenReturn(Optional.of(sampleOrder("order-1", "user-2")));

        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                getOrderUseCase.execute("order-1", new AuthenticatedUserContext("user-1", Set.of("CUSTOMER")))
        );

        assertEquals(ApplicationError.FORBIDDEN, exception.getError());
    }

    @Test
    void shouldReturnOrderForOwner() {
        when(orderRepository.findById("order-1")).thenReturn(Optional.of(sampleOrder("order-1", "user-1")));

        var result = getOrderUseCase.execute("order-1", new AuthenticatedUserContext("user-1", Set.of("CUSTOMER")));

        assertEquals("order-1", result.orderId());
        assertEquals("user-1", result.userId());
    }

    @Test
    void shouldAllowAdminToReadAnyOrder() {
        when(orderRepository.findById("order-1")).thenReturn(Optional.of(sampleOrder("order-1", "user-2")));

        var result = getOrderUseCase.execute("order-1", new AuthenticatedUserContext("admin-1", Set.of("ADMIN")));

        assertEquals("order-1", result.orderId());
        assertEquals("user-2", result.userId());
    }

    private Order sampleOrder(String orderId, String userId) {
        return Order.reconstitute(
                orderId,
                userId,
                OrderStatus.PENDING,
                BigDecimal.TEN,
                List.of(),
                List.of(),
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }
}
