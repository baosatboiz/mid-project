package com.example.orchestrationservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PaymentResultRequest(
    @NotBlank(message = "orderId is required")
    String orderId,

    @NotNull(message = "success is required")
    Boolean success,

    String transactionId,
    String reason
) {
}
