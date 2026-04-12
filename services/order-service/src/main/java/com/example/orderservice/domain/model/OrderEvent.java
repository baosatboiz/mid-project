package com.example.orderservice.domain.model;

import java.time.LocalDateTime;

public record OrderEvent(
        Long id,
        String eventType,
        String description,
        LocalDateTime createdAt
) {

    public static OrderEvent now(String eventType, String description) {
        return new OrderEvent(null, eventType, description, LocalDateTime.now());
    }
}
