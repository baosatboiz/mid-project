package com.example.paymentservice.application.command;

/**
 * Command xử lý kết quả giả lập payment callback.
 * Được gọi qua endpoint POST /api/v1/payments/mock-result.
 * Sau khi xử lý, payment service sẽ correlate kết quả về Camunda Orchestrator.
 *
 * @param paymentId     mã payment cần cập nhật
 * @param success       true = SUCCEEDED, false = FAILED
 * @param transactionId mã giao dịch bên ngoài (nullable khi thất bại)
 * @param failureReason lý do thất bại (nullable khi thành công)
 */
public record MockPaymentResultCommand(
        String paymentId,
        boolean success,
        String transactionId,
        String failureReason
) {}
