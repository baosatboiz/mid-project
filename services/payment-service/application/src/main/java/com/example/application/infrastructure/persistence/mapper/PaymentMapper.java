package com.example.application.infrastructure.persistence.mapper;

import com.example.application.domain.model.Payment;
import com.example.application.domain.model.PaymentEvent;
import com.example.application.infrastructure.persistence.entity.PaymentEventJpaEntity;
import com.example.application.infrastructure.persistence.entity.PaymentJpaEntity;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class PaymentMapper {

    public Payment toDomain(PaymentJpaEntity entity) {
        if (entity == null) return null;

        Payment payment = Payment.builder()
            .paymentId(entity.getPaymentId())
            .orderId(entity.getOrderId())
            .amount(entity.getAmount())
            .paymentMethod(entity.getPaymentMethod())
            .status(entity.getStatus())
            .transactionId(entity.getTransactionId())
            .failureReason(entity.getFailureReason())
            .createdAt(entity.getCreatedAt())
            .updatedAt(entity.getUpdatedAt())
            .build();

        if (entity.getEvents() != null) {
            payment.setEvents(entity.getEvents().stream()
                .map(e -> toDomainEvent(e, payment))
                .collect(Collectors.toList()));
        }

        return payment;
    }

    public PaymentEvent toDomainEvent(PaymentEventJpaEntity entity, Payment payment) {
        if (entity == null) return null;
        return PaymentEvent.builder()
            .id(entity.getId())
            .payment(payment)
            .eventType(entity.getEventType())
            .description(entity.getDescription())
            .createdAt(entity.getCreatedAt())
            .build();
    }

    public PaymentJpaEntity toEntity(Payment domain) {
        if (domain == null) return null;

        PaymentJpaEntity entity = new PaymentJpaEntity();
        entity.setPaymentId(domain.getPaymentId());
        entity.setOrderId(domain.getOrderId());
        entity.setAmount(domain.getAmount());
        entity.setPaymentMethod(domain.getPaymentMethod());
        entity.setStatus(domain.getStatus());
        entity.setTransactionId(domain.getTransactionId());
        entity.setFailureReason(domain.getFailureReason());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());

        if (domain.getEvents() != null) {
            entity.setEvents(domain.getEvents().stream()
                .map(e -> toEventEntity(e, entity))
                .collect(Collectors.toList()));
        }
        return entity;
    }

    public PaymentEventJpaEntity toEventEntity(PaymentEvent domain, PaymentJpaEntity paymentEntity) {
        if (domain == null) return null;
        PaymentEventJpaEntity entity = new PaymentEventJpaEntity();
        entity.setId(domain.getId());
        entity.setPayment(paymentEntity);
        entity.setEventType(domain.getEventType());
        entity.setDescription(domain.getDescription());
        entity.setCreatedAt(domain.getCreatedAt());
        return entity;
    }
}
