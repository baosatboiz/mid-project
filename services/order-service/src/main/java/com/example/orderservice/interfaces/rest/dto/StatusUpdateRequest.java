package com.example.orderservice.interfaces.rest.dto;

import com.example.orderservice.domain.model.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(
        @NotNull OrderStatus status,
        String reason
) {
}
