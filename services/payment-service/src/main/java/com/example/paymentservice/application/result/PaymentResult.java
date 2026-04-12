package com.example.paymentservice.application.result;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Kết quả trả về từ application layer cho tất cả use case liên quan đến Payment.
 * Là immutable record — chuyển đổi từ domain model sang dạng có thể serialize.
 */
public record PaymentResult(
        String paymentId,
        String orderId,
        BigDecimal amount,
        String paymentMethod,
        String status,
        String transactionId,
        String failureReason,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<PaymentEventResult> events
) {}
