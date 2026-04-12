package com.example.orderservice.interfaces.rest;

import com.example.orderservice.application.auth.AuthenticatedUserContext;
import com.example.orderservice.application.result.OrderResult;
import com.example.orderservice.application.usecase.CompensateOrderUseCase;
import com.example.orderservice.application.usecase.CreateOrderUseCase;
import com.example.orderservice.application.usecase.GetOrderUseCase;
import com.example.orderservice.application.usecase.GetOrdersByUserUseCase;
import com.example.orderservice.application.usecase.UpdateOrderStatusUseCase;
import com.example.orderservice.interfaces.rest.dto.ApiResponse;
import com.example.orderservice.interfaces.rest.dto.CompensationRequest;
import com.example.orderservice.interfaces.rest.dto.OrderCreateRequest;
import com.example.orderservice.interfaces.rest.dto.OrderResponse;
import com.example.orderservice.interfaces.rest.dto.StatusUpdateRequest;
import com.example.orderservice.interfaces.rest.auth.AuthenticatedUserContextResolver;
import com.example.orderservice.interfaces.rest.mapper.OrderRestMapper;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final UpdateOrderStatusUseCase updateOrderStatusUseCase;
    private final CompensateOrderUseCase compensateOrderUseCase;
    private final GetOrderUseCase getOrderUseCase;
    private final GetOrdersByUserUseCase getOrdersByUserUseCase;
    private final OrderRestMapper orderRestMapper;
    private final AuthenticatedUserContextResolver authenticatedUserContextResolver;

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @Valid @RequestBody OrderCreateRequest request,
            @RequestHeader(value = AuthenticatedUserContextResolver.AUTH_USER_ID_HEADER, required = false) String authUserId,
            @RequestHeader(value = AuthenticatedUserContextResolver.AUTH_USER_ROLES_HEADER, required = false) String authUserRoles
    ) {
        AuthenticatedUserContext authenticatedUserContext =
                authenticatedUserContextResolver.requireAuthenticated(authUserId, authUserRoles);
        OrderResult result = createOrderUseCase.execute(authenticatedUserContext.userId(), orderRestMapper.toCommand(request));
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(ApiResponse.success(orderRestMapper.toResponse(result)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<OrderResponse>> updateStatus(
            @PathVariable String id,
            @Valid @RequestBody StatusUpdateRequest request
    ) {
        OrderResult result = updateOrderStatusUseCase.execute(id, orderRestMapper.toCommand(request));
        return ResponseEntity.ok(ApiResponse.success(orderRestMapper.toResponse(result)));
    }

    @PostMapping("/{id}/compensation")
    public ResponseEntity<ApiResponse<OrderResponse>> compensate(
            @PathVariable String id,
            @RequestBody(required = false) CompensationRequest request
    ) {
        String reason = request == null ? "Saga Rollback" : request.reason();
        OrderResult result = compensateOrderUseCase.execute(id, reason);
        return ResponseEntity.ok(ApiResponse.success(orderRestMapper.toResponse(result)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrder(
            @PathVariable String id,
            @RequestHeader(value = AuthenticatedUserContextResolver.AUTH_USER_ID_HEADER, required = false) String authUserId,
            @RequestHeader(value = AuthenticatedUserContextResolver.AUTH_USER_ROLES_HEADER, required = false) String authUserRoles
    ) {
        AuthenticatedUserContext authenticatedUserContext =
                authenticatedUserContextResolver.requireAuthenticated(authUserId, authUserRoles);
        OrderResult result = getOrderUseCase.execute(id, authenticatedUserContext);
        return ResponseEntity.ok(ApiResponse.success(orderRestMapper.toResponse(result)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrdersByUserId(
            @PathVariable String userId,
            @RequestHeader(value = AuthenticatedUserContextResolver.AUTH_USER_ID_HEADER, required = false) String authUserId,
            @RequestHeader(value = AuthenticatedUserContextResolver.AUTH_USER_ROLES_HEADER, required = false) String authUserRoles
    ) {
        AuthenticatedUserContext authenticatedUserContext =
                authenticatedUserContextResolver.requireAuthenticated(authUserId, authUserRoles);
        List<OrderResponse> result = getOrdersByUserUseCase.executeForUser(userId, authenticatedUserContext).stream()
                .map(orderRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.success(result));
    }
}
