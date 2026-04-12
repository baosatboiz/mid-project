package com.example.paymentservice.infrastructure.persistence.mapper;

import com.example.paymentservice.domain.model.Payment;
import com.example.paymentservice.domain.model.PaymentEvent;
import com.example.paymentservice.infrastructure.persistence.entity.PaymentEventJpaEntity;
import com.example.paymentservice.infrastructure.persistence.entity.PaymentJpaEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Mapper chuyển đổi hai chiều giữa domain model và JPA entity.
 * Không sử dụng MapStruct để tránh coupling với codebase generation.
 */
@Component
public class PaymentPersistenceMapper {

    /**
     * JPA entity → Domain model (reconstitute aggregate).
     */
    public Payment toDomain(PaymentJpaEntity entity) {
        List<PaymentEvent> events = entity.getEvents() == null
                ? List.of()
                : entity.getEvents().stream()
                        .map(e -> new PaymentEvent(e.getId(), e.getEventType(), e.getDescription(), e.getCreatedAt()))
                        .toList();

        return Payment.reconstitute(
                entity.getPaymentId(),
                entity.getOrderId(),
                entity.getAmount(),
                entity.getPaymentMethod(),
                entity.getStatus(),
                entity.getTransactionId(),
                entity.getFailureReason(),
                events,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    /**
     * Domain model → JPA entity (prepare for persistence).
     */
    public PaymentJpaEntity toJpaEntity(Payment payment) {
        PaymentJpaEntity entity = PaymentJpaEntity.builder()
                .paymentId(payment.getPaymentId())
                .orderId(payment.getOrderId())
                .amount(payment.getAmount())
                .paymentMethod(payment.getPaymentMethod())
                .status(payment.getStatus())
                .transactionId(payment.getTransactionId())
                .failureReason(payment.getFailureReason())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();

        List<PaymentEventJpaEntity> eventEntities = new ArrayList<>();
        for (PaymentEvent event : payment.getEvents()) {
            eventEntities.add(PaymentEventJpaEntity.builder()
                    .id(event.id())
                    .payment(entity)
                    .eventType(event.eventType())
                    .description(event.description())
                    .createdAt(event.createdAt())
                    .build());
        }
        entity.setEvents(eventEntities);

        return entity;
    }
}
