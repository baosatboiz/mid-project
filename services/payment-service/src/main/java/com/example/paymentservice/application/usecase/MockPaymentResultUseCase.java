package com.example.paymentservice.application.usecase;

import com.example.paymentservice.application.command.MockPaymentResultCommand;
import com.example.paymentservice.application.exception.ApplicationError;
import com.example.paymentservice.application.exception.ApplicationException;
import com.example.paymentservice.application.mapper.PaymentApplicationMapper;
import com.example.paymentservice.application.port.PaymentCorrelator;
import com.example.paymentservice.application.result.PaymentResult;
import com.example.paymentservice.domain.exception.InvalidPaymentStateException;
import com.example.paymentservice.domain.model.Payment;
import com.example.paymentservice.domain.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use case xử lý kết quả giả lập callback thanh toán.
 *
 * Luồng (theo analysis-and-design-ddd.md §3.2):
 *   POST /api/v1/payments/mock-result (airbag/webhook gọi vào)
 *   → Tìm payment theo paymentId
 *   → Cập nhật status (SUCCEEDED / FAILED)
 *   → Lưu DB
 *   → Correlate "payment-message" về Camunda với orderId (business key)
 *   → Camunda tiếp tục:
 *       SUCCEEDED → ConfirmInventory → Order CONFIRMED
 *       FAILED    → ReleaseInventory → Order CANCELLED
 */
@Service
@RequiredArgsConstructor
public class MockPaymentResultUseCase {

    private final PaymentRepository paymentRepository;
    private final PaymentCorrelator paymentCorrelator;
    private final PaymentApplicationMapper mapper;

    @Transactional
    public PaymentResult execute(MockPaymentResultCommand command) {
        Payment payment = paymentRepository.findById(command.paymentId())
                .orElseThrow(() -> new ApplicationException(ApplicationError.PAYMENT_NOT_FOUND));

        // Idempotency check: Nếu payment đã được xử lý (không còn PENDING), trả về luôn
        if (payment.getStatus() != com.example.paymentservice.domain.model.PaymentStatus.PENDING) {
            return mapper.toResult(payment);
        }

        try {
            if (command.success()) {
                payment.markSucceeded(command.transactionId());
            } else {
                payment.markFailed(command.failureReason());
            }
        } catch (InvalidPaymentStateException e) {
            throw new ApplicationException(ApplicationError.INVALID_PAYMENT_STATE, e);
        }

        Payment saved = paymentRepository.save(payment);

        // Correlate kết quả về Camunda để Saga tiếp tục hoặc bồi hoàn
        try {
            paymentCorrelator.correlatePaymentResult(
                    saved.getOrderId(),
                    command.success(),
                    command.transactionId(),
                    command.failureReason()
            );
        } catch (ApplicationException exception) {
            throw exception;
        } catch (RuntimeException e) {
            throw new ApplicationException(ApplicationError.CORRELATION_FAILED, e);
        }

        return mapper.toResult(saved);
    }
}
