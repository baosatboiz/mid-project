package com.example.orderservice.interfaces.rest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record OrderCreateRequest(
        @NotBlank String userId,
        @NotEmpty List<@Valid OrderItemRequest> items
) {
}
