package com.example.paymentservice.interfaces.rest.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Response đầy đủ cho payment — trả về từ tất cả 3 endpoint:
 *   POST /api/v1/payments/initiate   → 201
 *   POST /api/v1/payments/mock-result → 200
 *   GET  /api/v1/payments/{paymentId} → 200
 */
public record PaymentResponse(
        String paymentId,
        String orderId,
        BigDecimal amount,
        String paymentMethod,
        String status,
        String transactionId,
        String failureReason,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<PaymentEventResponse> events
) {}
