package com.example.application.infrastructure.persistence.repository;

import com.example.application.infrastructure.persistence.entity.PaymentJpaEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentJpaRepository extends JpaRepository<PaymentJpaEntity, String> {
    @EntityGraph(attributePaths = "events")
    Optional<PaymentJpaEntity> findByPaymentId(String paymentId);

    @EntityGraph(attributePaths = "events")
    Optional<PaymentJpaEntity> findByOrderId(String orderId);
}
