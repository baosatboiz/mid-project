package com.example.paymentservice.interfaces.rest.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Request body cho POST /api/v1/payments/initiate.
 * Gọi bởi Workflow Worker sau khi reserve inventory thành công.
 */
public record InitiatePaymentRequest(

        @NotBlank(message = "orderId là bắt buộc")
        String orderId,

        @NotNull(message = "amount là bắt buộc")
        @DecimalMin(value = "0.01", message = "amount phải lớn hơn 0")
        BigDecimal amount,

        @NotBlank(message = "paymentMethod là bắt buộc")
        String paymentMethod
) {}
