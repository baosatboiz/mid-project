package com.example.orderservice;

import com.example.orderservice.application.command.CreateOrderCommand;
import com.example.orderservice.application.command.CreateOrderItemCommand;
import com.example.orderservice.application.exception.ApplicationError;
import com.example.orderservice.application.exception.ApplicationException;
import com.example.orderservice.application.port.CheckoutOrchestrator;
import com.example.orderservice.application.usecase.CreateOrderUseCase;
import com.example.orderservice.infrastructure.persistence.repository.SpringDataOrderRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

@SpringBootTest
class CreateOrderTransactionIntegrationTest {

    @Autowired
    private CreateOrderUseCase createOrderUseCase;

    @Autowired
    private SpringDataOrderRepository springDataOrderRepository;

    @MockBean
    private CheckoutOrchestrator checkoutOrchestrator;

    @Test
    void shouldRollbackDatabaseWhenSagaStartFails() {
        doThrow(new IllegalStateException("orchestrator down")).when(checkoutOrchestrator).startCheckout(any());

        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                createOrderUseCase.execute(new CreateOrderCommand(
                        "user-1",
                        List.of(new CreateOrderItemCommand("P01", 1, BigDecimal.TEN))
                ))
        );

        assertEquals(ApplicationError.SAGA_START_FAILED, exception.getError());
        assertEquals(0, springDataOrderRepository.count());
    }
}
