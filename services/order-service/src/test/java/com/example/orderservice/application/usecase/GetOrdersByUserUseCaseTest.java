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
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetOrdersByUserUseCaseTest {

    @Mock
    private OrderRepository orderRepository;

    private GetOrdersByUserUseCase getOrdersByUserUseCase;

    @BeforeEach
    void setUp() {
        getOrdersByUserUseCase = new GetOrdersByUserUseCase(orderRepository, new OrderApplicationMapper());
    }

    @Test
    void shouldRejectUserLookupWhenRequesterIsNotAdmin() {
        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                getOrdersByUserUseCase.executeForUser(
                        "user-2",
                        new AuthenticatedUserContext("user-1", Set.of("CUSTOMER"))
                )
        );

        assertEquals(ApplicationError.FORBIDDEN, exception.getError());
    }

    @Test
    void shouldAllowAdminToLookupOrdersForAnyUser() {
        when(orderRepository.findByUserId("user-2")).thenReturn(List.of(sampleOrder("order-2", "user-2")));

        var results = getOrdersByUserUseCase.executeForUser(
                "user-2",
                new AuthenticatedUserContext("admin-1", Set.of("ADMIN"))
        );

        assertEquals(1, results.size());
        assertEquals("user-2", results.get(0).userId());
        verify(orderRepository).findByUserId("user-2");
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
