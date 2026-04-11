package com.example.workflowworker.dto;

import java.math.BigDecimal;

public record PaymentInitiateRequest(String orderId, String userId, BigDecimal amount, String paymentMethod) {
}
