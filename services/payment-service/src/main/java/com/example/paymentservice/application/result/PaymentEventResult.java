package com.example.paymentservice.application.result;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Kết quả trả về từ application layer cho các use case liên quan đến PaymentEvent.
 */
public record PaymentEventResult(
        String eventType,
        String description,
        LocalDateTime createdAt
) {}
