package com.example.application.infrastructure.persistence.repository;

import com.example.application.infrastructure.persistence.entity.PaymentEventJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentEventJpaRepository extends JpaRepository<PaymentEventJpaEntity, Long> {
}
