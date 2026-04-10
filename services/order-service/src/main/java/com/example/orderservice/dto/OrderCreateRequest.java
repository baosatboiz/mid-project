package com.example.orderservice.dto;

import java.util.List;

public record OrderCreateRequest(
    String userId,
    List<OrderItemRequest> items
) {}
