package com.example.application.application.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MockPaymentResultRequest {
    private String paymentId;

    private String orderId;

    private Boolean success;

    private String status;

    private String transactionId;

    private String failureReason;
}
