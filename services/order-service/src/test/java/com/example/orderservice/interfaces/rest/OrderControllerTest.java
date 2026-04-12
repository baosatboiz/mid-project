package com.example.orderservice.interfaces.rest;

import com.example.orderservice.application.auth.AuthenticatedUserContext;
import com.example.orderservice.application.command.CreateOrderCommand;
import com.example.orderservice.application.command.UpdateOrderStatusCommand;
import com.example.orderservice.application.exception.ApplicationError;
import com.example.orderservice.application.exception.ApplicationException;
import com.example.orderservice.application.result.OrderItemResult;
import com.example.orderservice.application.result.OrderResult;
import com.example.orderservice.application.usecase.CompensateOrderUseCase;
import com.example.orderservice.application.usecase.CreateOrderUseCase;
import com.example.orderservice.application.usecase.GetOrderUseCase;
import com.example.orderservice.application.usecase.GetOrdersByUserUseCase;
import com.example.orderservice.application.usecase.UpdateOrderStatusUseCase;
import com.example.orderservice.domain.model.OrderStatus;
import com.example.orderservice.interfaces.rest.auth.AuthenticatedUserContextResolver;
import com.example.orderservice.interfaces.rest.exception.GlobalExceptionHandler;
import com.example.orderservice.interfaces.rest.mapper.OrderRestMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
@Import({OrderRestMapper.class, GlobalExceptionHandler.class, AuthenticatedUserContextResolver.class})
class OrderControllerTest {

    private static final String AUTH_USER_ID_HEADER = AuthenticatedUserContextResolver.AUTH_USER_ID_HEADER;
    private static final String AUTH_USER_ROLES_HEADER = AuthenticatedUserContextResolver.AUTH_USER_ROLES_HEADER;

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
    void shouldReturnAcceptedWhenCreatingOrderFromAuthenticatedHeader() throws Exception {
        when(createOrderUseCase.execute(eq("user-1"), any(CreateOrderCommand.class)))
                .thenReturn(sampleResult("user-1", OrderStatus.PENDING));

        mockMvc.perform(post("/api/v1/orders")
                        .header(AUTH_USER_ID_HEADER, "user-1")
                        .header(AUTH_USER_ROLES_HEADER, "CUSTOMER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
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
                .andExpect(jsonPath("$.result.userId").value("user-1"))
                .andExpect(jsonPath("$.result.status").value("PENDING"));

        verify(createOrderUseCase).execute(eq("user-1"), argThat((CreateOrderCommand command) ->
                command.items().size() == 1 && "P01".equals(command.items().get(0).productId())
        ));
    }

    @Test
    void shouldRejectCreateOrderWhenAuthHeaderMissing() throws Exception {
        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "items": [
                                    {
                                      "productId": "P01",
                                      "quantity": 2,
                                      "price": 10
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(1008));
    }

    @Test
    void shouldRejectCreateOrderWhenClientSendsUnsupportedFields() throws Exception {
        mockMvc.perform(post("/api/v1/orders")
                        .header(AUTH_USER_ID_HEADER, "user-1")
                        .header(AUTH_USER_ROLES_HEADER, "CUSTOMER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": "spoofed-user",
                                  "items": [
                                    {
                                      "productId": "P01",
                                      "quantity": 2,
                                      "price": 10
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(1006));
    }

    @Test
    void shouldForwardAdminContextWhenGettingOrder() throws Exception {
        when(getOrderUseCase.execute(eq("order-1"), any(AuthenticatedUserContext.class)))
                .thenReturn(sampleResult("user-2", OrderStatus.WAITING_PAYMENT));

        mockMvc.perform(get("/api/v1/orders/order-1")
                        .header(AUTH_USER_ID_HEADER, "admin-1")
                        .header(AUTH_USER_ROLES_HEADER, "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.orderId").value("order-1"))
                .andExpect(jsonPath("$.result.userId").value("user-2"));

        verify(getOrderUseCase).execute(eq("order-1"), argThat((AuthenticatedUserContext context) ->
                "admin-1".equals(context.userId()) && context.isAdmin()
        ));
    }

    @Test
    void shouldReturnForbiddenWhenNonAdminCallsUserLookup() throws Exception {
        when(getOrdersByUserUseCase.executeForUser(eq("user-2"), any(AuthenticatedUserContext.class)))
                .thenThrow(new ApplicationException(ApplicationError.FORBIDDEN));

        mockMvc.perform(get("/api/v1/orders/user/user-2")
                        .header(AUTH_USER_ID_HEADER, "user-1")
                        .header(AUTH_USER_ROLES_HEADER, "CUSTOMER"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(1009));
    }

    @Test
    void shouldUpdateStatusUsingNewStateModelWithoutAuthHeaders() throws Exception {
        when(updateOrderStatusUseCase.execute(eq("order-1"), any(UpdateOrderStatusCommand.class)))
                .thenReturn(sampleResult("user-1", OrderStatus.WAITING_PAYMENT));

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

    private OrderResult sampleResult(String userId, OrderStatus status) {
        return new OrderResult(
                "order-1",
                userId,
                status,
                BigDecimal.valueOf(20),
                List.of(new OrderItemResult(1L, "P01", 2, BigDecimal.TEN)),
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }
}
