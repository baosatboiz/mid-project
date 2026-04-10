package com.example.orderservice.controller;

import com.example.orderservice.dto.*;
import com.example.orderservice.service.OrderService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(@RequestBody OrderCreateRequest request) {
        return ResponseEntity.ok(success(orderService.createOrder(request)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<OrderResponse>> updateStatus(
            @PathVariable String id, 
            @RequestBody StatusUpdateRequest request) {
        return ResponseEntity.ok(success(orderService.updateOrderStatus(id, request)));
    }

    @PostMapping("/{id}/compensation")
    public ResponseEntity<ApiResponse<OrderResponse>> compensate(
            @PathVariable String id, 
            @RequestBody(required = false) CompensationRequest request) {
        String reason = (request != null && request.reason() != null) ? request.reason() : "Saga Rollback";
        return ResponseEntity.ok(success(orderService.compensateOrder(id, reason)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrdersByUserId(@PathVariable String userId) {
        return ResponseEntity.ok(success(orderService.getOrdersByUserId(userId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrder(@PathVariable String id) {
        return ResponseEntity.ok(success(orderService.getOrder(id)));
    }

    private <T> ApiResponse<T> success(T result) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setCode(1000);
        response.setMessage("Operation successful");
        response.setResult(result);
        return response;
    }
}
