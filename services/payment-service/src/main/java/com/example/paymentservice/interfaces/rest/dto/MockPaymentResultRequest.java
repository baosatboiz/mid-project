package com.example.paymentservice.interfaces.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Request body cho POST /api/v1/payments/mock-result.
 * Giả lập webhook/callback từ payment gateway gửi kết quả về.
 *
 * status phải là "SUCCEEDED" hoặc "FAILED" (theo payment-service.yaml).
 */
public record MockPaymentResultRequest(

        @NotBlank(message = "paymentId là bắt buộc")
        String paymentId,

        @NotBlank(message = "status là bắt buộc (SUCCEEDED hoặc FAILED)")
        @Pattern(regexp = "^(SUCCEEDED|FAILED)$", message = "status phải là SUCCEEDED hoặc FAILED")
        String status,

        String transactionId,

        String failureReason
) {}
