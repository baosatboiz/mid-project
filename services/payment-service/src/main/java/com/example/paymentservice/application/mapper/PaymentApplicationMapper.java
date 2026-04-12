package com.example.paymentservice.application.mapper;

import com.example.paymentservice.application.result.PaymentEventResult;
import com.example.paymentservice.application.result.PaymentResult;
import com.example.paymentservice.domain.model.Payment;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper chuyển đổi giữa domain model và application result.
 * Tách biệt hoàn toàn khỏi HTTP layer.
 */
@Component
public class PaymentApplicationMapper {

    public PaymentResult toResult(Payment payment) {
        List<PaymentEventResult> eventResults = payment.getEvents().stream()
                .map(e -> new PaymentEventResult(e.eventType(), e.description(), e.createdAt()))
                .toList();

        return new PaymentResult(
                payment.getPaymentId(),
                payment.getOrderId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getStatus().name(),
                payment.getTransactionId(),
                payment.getFailureReason(),
                payment.getCreatedAt(),
                payment.getUpdatedAt(),
                eventResults
        );
    }
}
