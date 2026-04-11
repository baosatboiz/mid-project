package com.example.orderservice.interfaces.rest;

import com.example.orderservice.application.command.CreateOrderCommand;
import com.example.orderservice.application.command.UpdateOrderStatusCommand;
import com.example.orderservice.application.result.OrderItemResult;
import com.example.orderservice.application.result.OrderResult;
import com.example.orderservice.application.usecase.CompensateOrderUseCase;
import com.example.orderservice.application.usecase.CreateOrderUseCase;
import com.example.orderservice.application.usecase.GetOrderUseCase;
import com.example.orderservice.application.usecase.GetOrdersByUserUseCase;
import com.example.orderservice.application.usecase.UpdateOrderStatusUseCase;
import com.example.orderservice.domain.model.OrderStatus;
import com.example.orderservice.interfaces.rest.exception.GlobalExceptionHandler;
import com.example.orderservice.interfaces.rest.mapper.OrderRestMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
@Import({OrderRestMapper.class, GlobalExceptionHandler.class})
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CreateOrderUseCase createOrderUseCase;

    @MockBean
    private UpdateOrderStatusUseCase updateOrderStatusUseCase;

    @MockBean
    private CompensateOrderUseCase compensateOrderUseCase;

    @MockBean
    private GetOrderUseCase getOrderUseCase;

    @MockBean
    private GetOrdersByUserUseCase getOrdersByUserUseCase;

    @Test
    void shouldReturnAcceptedWhenCreatingOrder() throws Exception {
        when(createOrderUseCase.execute(any(CreateOrderCommand.class))).thenReturn(sampleResult(OrderStatus.PENDING));

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": "user-1",
                                  "items": [
                                    {
                                      "productId": "P01",
                                      "quantity": 2,
                                      "price": 10
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.code").value(1000))
                .andExpect(jsonPath("$.result.status").value("PENDING"));
    }

    @Test
    void shouldUpdateStatusUsingNewStateModel() throws Exception {
        when(updateOrderStatusUseCase.execute(eq("order-1"), any(UpdateOrderStatusCommand.class)))
                .thenReturn(sampleResult(OrderStatus.WAITING_PAYMENT));

        mockMvc.perform(patch("/api/v1/orders/order-1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "WAITING_PAYMENT",
                                  "reason": "Inventory reserved"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.status").value("WAITING_PAYMENT"));
    }

    private OrderResult sampleResult(OrderStatus status) {
        return new OrderResult(
                "order-1",
                "user-1",
                status,
                BigDecimal.valueOf(20),
                List.of(new OrderItemResult(1L, "P01", 2, BigDecimal.TEN)),
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }
}
