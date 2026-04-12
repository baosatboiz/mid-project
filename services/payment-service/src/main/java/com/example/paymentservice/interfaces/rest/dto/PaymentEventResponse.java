package com.example.paymentservice.interfaces.rest.dto;

import java.time.LocalDateTime;

/**
 * Response cho từng payment event trong lịch sử của một payment.
 */
public record PaymentEventResponse(
        String eventType,
        String description,
        LocalDateTime createdAt
) {}
