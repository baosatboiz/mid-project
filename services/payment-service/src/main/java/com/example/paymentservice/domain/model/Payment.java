package com.example.paymentservice.domain.model;

import com.example.paymentservice.domain.exception.InvalidPaymentStateException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Payment Aggregate Root — Payment Management Context.
 *
 * Theo phân tích DDD (§2.3):
 *   Owned Data: paymentId, orderId, amount, status, paymentMethod, transactionId
 *
 * Domain Events:
 *   - PaymentInitiated (khi initiate)
 *   - PaymentSucceeded (khi markSucceeded)
 *   - PaymentFailed    (khi markFailed)
 *
 * Pure POJO — không phụ thuộc framework.
 */
public class Payment {

    private final String paymentId;
    private final String orderId;
    private final BigDecimal amount;
    private final String paymentMethod;
    private PaymentStatus status;
    private String transactionId;
    private String failureReason;
    private final List<PaymentEvent> events;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Payment(
            String paymentId,
            String orderId,
            BigDecimal amount,
            String paymentMethod,
            PaymentStatus status,
            String transactionId,
            String failureReason,
            List<PaymentEvent> events,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.transactionId = transactionId;
        this.failureReason = failureReason;
        this.events = new ArrayList<>(events);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Khởi tạo payment mới với trạng thái PENDING.
     * Trigger domain event: PaymentInitiated.
     */
    public static Payment initiate(String orderId, BigDecimal amount, String paymentMethod) {
        Payment payment = new Payment(
                null,
                orderId,
                amount,
                paymentMethod,
                PaymentStatus.PENDING,
                null,
                null,
                List.of(),
                null,
                null
        );
        payment.recordEvent("PaymentInitiated",
                "Payment created for order " + orderId + " with method " + paymentMethod);
        return payment;
    }

    /**
     * Khôi phục aggregate từ persistence layer.
     */
    public static Payment reconstitute(
            String paymentId,
            String orderId,
            BigDecimal amount,
            String paymentMethod,
            PaymentStatus status,
            String transactionId,
            String failureReason,
            List<PaymentEvent> events,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        return new Payment(paymentId, orderId, amount, paymentMethod,
                status, transactionId, failureReason, events, createdAt, updatedAt);
    }

    /**
     * Chuyển trạng thái sang SUCCEEDED sau khi callback xác nhận thành công.
     * Trigger domain event: PaymentSucceeded.
     *
     * @param transactionId mã giao dịch bên ngoài
     */
    public void markSucceeded(String transactionId) {
        ensureStatus(PaymentStatus.PENDING, "Payment đã được xử lý, không thể cập nhật lại kết quả");
        this.status = PaymentStatus.SUCCEEDED;
        this.transactionId = transactionId;
        this.updatedAt = LocalDateTime.now();
        recordEvent("PaymentSucceeded",
                "Payment succeeded with transactionId=" + transactionId);
    }

    /**
     * Chuyển trạng thái sang FAILED sau khi callback báo thất bại.
     * Trigger domain event: PaymentFailed.
     *
     * @param failureReason lý do thất bại
     */
    public void markFailed(String failureReason) {
        ensureStatus(PaymentStatus.PENDING, "Payment đã được xử lý, không thể cập nhật lại kết quả");
        this.status = PaymentStatus.FAILED;
        this.failureReason = failureReason;
        this.updatedAt = LocalDateTime.now();
        recordEvent("PaymentFailed",
                "Payment failed: " + defaultReason(failureReason, "No reason provided"));
    }

    // ─── Private helpers ───────────────────────────────────────────────────────

    private void ensureStatus(PaymentStatus expected, String message) {
        if (this.status != expected) {
            throw new InvalidPaymentStateException(message + ": trạng thái hiện tại là " + status);
        }
    }

    private void recordEvent(String eventType, String description) {
        this.events.add(PaymentEvent.now(eventType, description));
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        this.updatedAt = LocalDateTime.now();
    }

    private String defaultReason(String reason, String fallback) {
        return (reason == null || reason.isBlank()) ? fallback : reason;
    }

    // ─── Getters (no setters — domain integrity) ───────────────────────────────

    public String getPaymentId() { return paymentId; }
    public String getOrderId() { return orderId; }
    public BigDecimal getAmount() { return amount; }
    public String getPaymentMethod() { return paymentMethod; }
    public PaymentStatus getStatus() { return status; }
    public String getTransactionId() { return transactionId; }
    public String getFailureReason() { return failureReason; }
    public List<PaymentEvent> getEvents() { return Collections.unmodifiableList(events); }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
