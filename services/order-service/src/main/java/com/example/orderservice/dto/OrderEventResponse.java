package com.example.orderservice.dto;

import java.time.LocalDateTime;

public record OrderEventResponse(
    Long id,
    String eventType,
    String description,
    LocalDateTime createdAt
) {}
