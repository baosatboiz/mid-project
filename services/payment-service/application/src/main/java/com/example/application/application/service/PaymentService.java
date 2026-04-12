package com.example.application.application.service;

import com.example.application.application.dto.InitiatePaymentRequest;
import com.example.application.application.dto.MockPaymentResultRequest;
import com.example.application.application.dto.PaymentDetailResponse;
import com.example.application.application.dto.PaymentEventResponse;
import com.example.application.domain.model.Payment;
import com.example.application.domain.model.PaymentEvent;
import com.example.application.application.exception.AppException;
import com.example.application.domain.repository.PaymentEventRepository;
import com.example.application.domain.repository.PaymentRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class PaymentService {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_SUCCEEDED = "SUCCEEDED";
    private static final String STATUS_FAILED = "FAILED";

    private final PaymentRepository paymentRepository;
    private final PaymentEventRepository paymentEventRepository;
    private final com.example.application.infrastructure.camunda.CamundaClient camundaClient;

    public PaymentService(PaymentRepository paymentRepository, 
                          PaymentEventRepository paymentEventRepository,
                          com.example.application.infrastructure.camunda.CamundaClient camundaClient) {
        this.paymentRepository = paymentRepository;
        this.paymentEventRepository = paymentEventRepository;
        this.camundaClient = camundaClient;
    }

    @Transactional
    public PaymentDetailResponse initiate(InitiatePaymentRequest request) {
        // idempotency: return existing payment for the same orderId
        return paymentRepository.findByOrderId(request.getOrderId())
            .map(this::toDetailResponse)
            .orElseGet(() -> createPaymentSafe(request));
    }

    private PaymentDetailResponse createPaymentSafe(InitiatePaymentRequest request) {
        try {
            return createPayment(request);
        } catch (DataIntegrityViolationException e) {
            // In case of concurrent requests creating payment for the same orderId, 
            // the unique constraint on order_id will throw DataIntegrityViolationException.
            // We catch it and fetch the payment created by the other thread.
            Payment payment = paymentRepository.findByOrderId(request.getOrderId())
                .orElseThrow(() -> new AppException(5000, "Failed to retrieve concurrent payment creation"));
            return toDetailResponse(payment);
        }
    }

    @Transactional
    public PaymentDetailResponse mockResult(MockPaymentResultRequest request) {
        Payment payment;
        if (request.getPaymentId() != null && !request.getPaymentId().isBlank()) {
            payment = paymentRepository.findByPaymentId(request.getPaymentId())
                .orElseThrow(() -> new AppException(7001, "Payment not found"));
        } else if (request.getOrderId() != null && !request.getOrderId().isBlank()) {
            payment = paymentRepository.findByOrderId(request.getOrderId())
                .orElseThrow(() -> new AppException(7001, "Payment for order not found"));
        } else {
            throw new AppException(4000, "OrderId or PaymentId is required");
        }

        String normalizedStatus;
        if (request.getSuccess() != null) {
            normalizedStatus = request.getSuccess() ? STATUS_SUCCEEDED : STATUS_FAILED;
        } else {
            normalizedStatus = normalizeResultStatus(request.getStatus());
        }

        if (!STATUS_PENDING.equals(payment.getStatus())) {
            return toDetailResponse(payment);
        }

        payment.setStatus(normalizedStatus);
        payment.setTransactionId(blankToNull(request.getTransactionId()));
        payment.setFailureReason(STATUS_FAILED.equals(normalizedStatus) ? blankToNull(request.getFailureReason()) : null);
        paymentRepository.save(payment);

        addEvent(payment, normalizedStatus, buildResultDescription(payment));

        // Notify Camunda
        camundaClient.correlatePaymentResult(payment.getOrderId(), STATUS_SUCCEEDED.equals(normalizedStatus));

        return toDetailResponse(payment);
    }

    @Transactional(readOnly = true)
    public PaymentDetailResponse getPayment(String paymentId) {
        Payment payment = paymentRepository.findByPaymentId(paymentId)
            .orElseThrow(() -> new AppException(7001, "Payment not found"));
        return toDetailResponse(payment);
    }

    private PaymentDetailResponse createPayment(InitiatePaymentRequest request) {
        Payment payment = new Payment();
        payment.setPaymentId("pay_" + UUID.randomUUID());
        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod().trim());
        payment.setStatus(STATUS_PENDING);

        Payment saved = paymentRepository.save(payment);
        addEvent(saved, "PAYMENT_INITIATED", "Payment created and waiting for callback result");
        return toDetailResponse(saved);
    }

    private void addEvent(Payment payment, String eventType, String description) {
        PaymentEvent event = new PaymentEvent();
        event.setPayment(payment);
        event.setEventType(eventType);
        event.setDescription(description);
        paymentEventRepository.save(event);
        payment.getEvents().add(event);
    }

    private String normalizeResultStatus(String status) {
        String normalized = status == null ? "" : status.trim().toUpperCase(Locale.ROOT);
        if (STATUS_SUCCEEDED.equals(normalized) || STATUS_FAILED.equals(normalized)) {
            return normalized;
        }
        throw new AppException(7002, "Payment status must be SUCCEEDED or FAILED");
    }

    private String buildResultDescription(Payment payment) {
        if (STATUS_SUCCEEDED.equals(payment.getStatus())) {
            return "Payment callback marked transaction as successful";
        }
        return "Payment callback marked transaction as failed";
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private PaymentDetailResponse toDetailResponse(Payment payment) {
        List<PaymentEventResponse> events = payment.getEvents().stream()
            .sorted(Comparator.comparing(PaymentEvent::getCreatedAt))
            .map(event -> PaymentEventResponse.builder()
                .eventType(event.getEventType())
                .description(event.getDescription())
                .createdAt(event.getCreatedAt())
                .build())
            .toList();

        return PaymentDetailResponse.builder()
            .paymentId(payment.getPaymentId())
            .orderId(payment.getOrderId())
            .amount(payment.getAmount())
            .paymentMethod(payment.getPaymentMethod())
            .status(payment.getStatus())
            .transactionId(payment.getTransactionId())
            .failureReason(payment.getFailureReason())
            .createdAt(payment.getCreatedAt())
            .updatedAt(payment.getUpdatedAt())
            .events(events)
            .build();
    }
}
