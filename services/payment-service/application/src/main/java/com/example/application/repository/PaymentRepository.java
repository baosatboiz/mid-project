package com.example.application.repository;

import com.example.application.entity.Payment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, String> {
    @EntityGraph(attributePaths = "events")
    Optional<Payment> findByPaymentId(String paymentId);

    @EntityGraph(attributePaths = "events")
    Optional<Payment> findByOrderId(String orderId);
}
