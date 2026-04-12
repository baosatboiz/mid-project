package com.example.paymentservice.application.port;

/**
 * Port định nghĩa contract để correlate kết quả payment về Camunda Orchestrator.
 *
 * Luồng (theo analysis-and-design-ddd.md §3.2 Payment Service):
 *   Payment Service → Orchestration Service: correlate payment result
 *
 * Business key là orderId — Camunda dùng để tìm đúng process instance đang chờ.
 * Được implement ở tầng infrastructure (HttpPaymentCorrelator).
 */
public interface PaymentCorrelator {

    /**
     * Gửi kết quả thanh toán về Camunda để tiếp tục hoặc bồi hoàn Saga.
     *
     * @param orderId       business key của process instance Camunda
     * @param success       true → Saga tiếp tục Confirm; false → Saga chuyển sang Release
     */
    void correlatePaymentResult(String orderId, boolean success, String transactionId, String reason);
}
