package com.example.application.domain.repository;

import com.example.application.domain.model.Payment;
import java.util.Optional;

public interface PaymentRepository {
    Optional<Payment> findByPaymentId(String paymentId);
    Optional<Payment> findByOrderId(String orderId);
    Payment save(Payment payment);
}
