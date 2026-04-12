package com.example.paymentservice.domain.repository;

import com.example.paymentservice.domain.model.Payment;

import java.util.Optional;

/**
 * Port định nghĩa contract lưu trữ Payment.
 * Interface thuần domain — không phụ thuộc JPA hay bất kỳ framework nào.
 * Được implement ở tầng infrastructure.
 */
public interface PaymentRepository {

    /**
     * Lưu hoặc cập nhật payment (insert nếu paymentId null, update nếu có).
     */
    Payment save(Payment payment);

    /**
     * Tìm payment theo paymentId.
     */
    Optional<Payment> findById(String paymentId);

    /**
     * Tìm payment theo orderId (mỗi order chỉ có 1 payment active).
     */
    Optional<Payment> findByOrderId(String orderId);
}
