package com.example.orderservice.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrderCreateRequest(
    String userId,
    List<OrderItemRequest> items
) {}
