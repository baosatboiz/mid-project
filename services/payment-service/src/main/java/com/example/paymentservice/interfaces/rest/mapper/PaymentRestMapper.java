package com.example.paymentservice.interfaces.rest.mapper;

import com.example.paymentservice.application.command.InitiatePaymentCommand;
import com.example.paymentservice.application.command.MockPaymentResultCommand;
import com.example.paymentservice.application.result.PaymentResult;
import com.example.paymentservice.interfaces.rest.dto.InitiatePaymentRequest;
import com.example.paymentservice.interfaces.rest.dto.MockPaymentResultRequest;
import com.example.paymentservice.interfaces.rest.dto.PaymentEventResponse;
import com.example.paymentservice.interfaces.rest.dto.PaymentResponse;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper chuyển đổi giữa HTTP DTO (interfaces layer) và Application command/result.
 */
@Component
public class PaymentRestMapper {

    public InitiatePaymentCommand toCommand(InitiatePaymentRequest request) {
        return new InitiatePaymentCommand(
                request.orderId(),
                request.amount(),
                request.paymentMethod()
        );
    }

    public MockPaymentResultCommand toCommand(MockPaymentResultRequest request) {
        boolean isSuccess = "SUCCEEDED".equalsIgnoreCase(request.status());
        return new MockPaymentResultCommand(
                request.paymentId(),
                isSuccess,
                request.transactionId(),
                request.failureReason()
        );
    }

    public PaymentResponse toResponse(PaymentResult result) {
        List<PaymentEventResponse> eventResponses = result.events().stream()
                .map(e -> new PaymentEventResponse(e.eventType(), e.description(), e.createdAt()))
                .toList();

        return new PaymentResponse(
                result.paymentId(),
                result.orderId(),
                result.amount(),
                result.paymentMethod(),
                result.status(),
                result.transactionId(),
                result.failureReason(),
                result.createdAt(),
                result.updatedAt(),
                eventResponses
        );
    }
}
