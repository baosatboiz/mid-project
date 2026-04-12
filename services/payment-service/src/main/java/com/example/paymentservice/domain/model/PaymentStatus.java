package com.example.paymentservice.domain.model;

/**
 * Trạng thái của payment record trong vòng đời Saga.
 * - PENDING: payment đã được khởi tạo, đang chờ kết quả callback/mock
 * - SUCCEEDED: payment thành công, Saga tiếp tục Confirm Inventory → Order CONFIRMED
 * - FAILED: payment thất bại, Saga tiếp tục Release Inventory → Order CANCELLED
 */
public enum PaymentStatus {
    PENDING,
    SUCCEEDED,
    FAILED
}
