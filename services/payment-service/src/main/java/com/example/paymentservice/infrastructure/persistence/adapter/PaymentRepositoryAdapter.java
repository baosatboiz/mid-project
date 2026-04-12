package com.example.paymentservice.infrastructure.persistence.adapter;

import com.example.paymentservice.domain.model.Payment;
import com.example.paymentservice.domain.repository.PaymentRepository;
import com.example.paymentservice.infrastructure.persistence.mapper.PaymentPersistenceMapper;
import com.example.paymentservice.infrastructure.persistence.repository.SpringDataPaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Adapter triển khai PaymentRepository (domain port) bằng Spring Data JPA.
 * Dependency direction: infrastructure → domain (đúng DDD).
 */
@Repository
@RequiredArgsConstructor
public class PaymentRepositoryAdapter implements PaymentRepository {

    private final SpringDataPaymentRepository springDataPaymentRepository;
    private final PaymentPersistenceMapper paymentPersistenceMapper;

    @Override
    public Payment save(Payment payment) {
        return paymentPersistenceMapper.toDomain(
                springDataPaymentRepository.save(paymentPersistenceMapper.toJpaEntity(payment))
        );
    }

    @Override
    public Optional<Payment> findById(String paymentId) {
        return springDataPaymentRepository.findById(paymentId)
                .map(paymentPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Payment> findByOrderId(String orderId) {
        return springDataPaymentRepository.findByOrderId(orderId)
                .map(paymentPersistenceMapper::toDomain);
    }
}
