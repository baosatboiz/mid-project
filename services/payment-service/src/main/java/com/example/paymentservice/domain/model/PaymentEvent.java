package com.example.paymentservice.domain.model;

import java.time.LocalDateTime;

/**
 * Domain event ghi lại lịch sử thay đổi trạng thái payment.
 * Là immutable record — không có setter.
 */
public record PaymentEvent(
        Long id,
        String eventType,
        String description,
        LocalDateTime createdAt
) {

    /**
     * Tạo mới PaymentEvent tại thời điểm hiện tại (chưa có id).
     */
    public static PaymentEvent now(String eventType, String description) {
        return new PaymentEvent(null, eventType, description, LocalDateTime.now());
    }
}
