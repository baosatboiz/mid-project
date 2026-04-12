package com.example.orderservice.application.usecase;

import com.example.orderservice.application.command.CreateOrderCommand;
import com.example.orderservice.application.command.CreateOrderItemCommand;
import com.example.orderservice.application.exception.ApplicationError;
import com.example.orderservice.application.exception.ApplicationException;
import com.example.orderservice.application.mapper.OrderApplicationMapper;
import com.example.orderservice.application.port.CheckoutOrchestrator;
import com.example.orderservice.domain.model.Order;
import com.example.orderservice.domain.repository.OrderRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateOrderUseCaseTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CheckoutOrchestrator checkoutOrchestrator;

    private CreateOrderUseCase createOrderUseCase;

    @BeforeEach
    void setUp() {
        createOrderUseCase = new CreateOrderUseCase(orderRepository, checkoutOrchestrator, new OrderApplicationMapper());
    }

    @Test
    void shouldCreateOrderAndStartSaga() {
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> {
                    Order order = invocation.getArgument(0);
                    return Order.reconstitute(
                            "order-1",
                            order.getUserId(),
                            order.getStatus(),
                            order.getTotalAmount(),
                            order.getItems(),
                            order.getEvents(),
                            order.getCreatedAt(),
                            order.getUpdatedAt()
                    );
                });

        var result = createOrderUseCase.execute("user-1", new CreateOrderCommand(
                List.of(new CreateOrderItemCommand("P01", 2, BigDecimal.TEN))
        ));

        assertEquals("order-1", result.orderId());
        verify(orderRepository, times(2)).save(any(Order.class));
        verify(checkoutOrchestrator).startCheckout(any());
    }

    @Test
    void shouldFailWhenItemsMissing() {
        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                createOrderUseCase.execute("user-1", new CreateOrderCommand(List.of()))
        );

        assertEquals(ApplicationError.MISSING_REQUIRED_FIELD, exception.getError());
    }

    @Test
    void shouldFailWhenAuthenticatedUserMissing() {
        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                createOrderUseCase.execute(" ", new CreateOrderCommand(
                        List.of(new CreateOrderItemCommand("P01", 1, BigDecimal.ONE))
                ))
        );

        assertEquals(ApplicationError.UNAUTHORIZED, exception.getError());
    }

    @Test
    void shouldWrapSagaStartFailure() {
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> {
                    Order order = invocation.getArgument(0);
                    return Order.reconstitute(
                            "order-1",
                            order.getUserId(),
                            order.getStatus(),
                            order.getTotalAmount(),
                            order.getItems(),
                            order.getEvents(),
                            order.getCreatedAt(),
                            order.getUpdatedAt()
                    );
                });
        doThrow(new IllegalStateException("boom")).when(checkoutOrchestrator).startCheckout(any());

        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                createOrderUseCase.execute("user-1", new CreateOrderCommand(
                        List.of(new CreateOrderItemCommand("P01", 1, BigDecimal.ONE))
                ))
        );

        assertEquals(ApplicationError.SAGA_START_FAILED, exception.getError());
    }
}
