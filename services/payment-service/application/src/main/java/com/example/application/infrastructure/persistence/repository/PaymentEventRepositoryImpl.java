package com.example.application.infrastructure.persistence.repository;

import com.example.application.domain.model.PaymentEvent;
import com.example.application.domain.repository.PaymentEventRepository;
import com.example.application.infrastructure.persistence.entity.PaymentEventJpaEntity;
import com.example.application.infrastructure.persistence.mapper.PaymentMapper;
import org.springframework.stereotype.Repository;

@Repository
public class PaymentEventRepositoryImpl implements PaymentEventRepository {

    private final PaymentEventJpaRepository jpaRepository;
    private final PaymentMapper mapper;

    public PaymentEventRepositoryImpl(PaymentEventJpaRepository jpaRepository, PaymentMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public PaymentEvent save(PaymentEvent event) {
        PaymentEventJpaEntity entity = mapper.toEventEntity(event, mapper.toEntity(event.getPayment()));
        PaymentEventJpaEntity saved = jpaRepository.save(entity);
        return mapper.toDomainEvent(saved, event.getPayment());
    }
}
