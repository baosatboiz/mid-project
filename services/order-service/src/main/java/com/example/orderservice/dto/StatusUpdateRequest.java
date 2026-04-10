package com.example.orderservice.dto;

import com.example.orderservice.entity.OrderStatus;

public record StatusUpdateRequest(
    OrderStatus status,
    String reason
) {}
