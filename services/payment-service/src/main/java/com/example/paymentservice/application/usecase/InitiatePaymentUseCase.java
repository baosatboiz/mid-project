package com.example.paymentservice.application.usecase;

import com.example.paymentservice.application.command.InitiatePaymentCommand;
import com.example.paymentservice.application.exception.ApplicationError;
import com.example.paymentservice.application.exception.ApplicationException;
import com.example.paymentservice.application.mapper.PaymentApplicationMapper;
import com.example.paymentservice.application.result.PaymentResult;
import com.example.paymentservice.domain.model.Payment;
import com.example.paymentservice.domain.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use case khởi tạo payment.
 *
 * Luồng (theo analysis-and-design-ddd.md §3.2):
 *   Camunda → [Topic: initiate-payment] → POST /api/v1/payments/initiate
 *   → Tạo Payment(PENDING) → Lưu DB → Trả 201 Created
 *   → Camunda tiếp tục chờ "payment-message" correlation
 */
@Service
@RequiredArgsConstructor
public class InitiatePaymentUseCase {

    private final PaymentRepository paymentRepository;
    private final PaymentApplicationMapper mapper;

    @Transactional
    public PaymentResult execute(InitiatePaymentCommand command) {
        if (command.orderId() == null || command.orderId().isBlank()) {
            throw new ApplicationException(ApplicationError.MISSING_REQUIRED_FIELD);
        }
        if (command.amount() == null || command.amount().signum() <= 0) {
            throw new ApplicationException(ApplicationError.MISSING_REQUIRED_FIELD);
        }
        if (command.paymentMethod() == null || command.paymentMethod().isBlank()) {
            throw new ApplicationException(ApplicationError.MISSING_REQUIRED_FIELD);
        }

        // Idempotency check: Nếu đã tồn tại payment cho orderId này, trả về kết quả luôn
        var existingPayment = paymentRepository.findByOrderId(command.orderId());
        if (existingPayment.isPresent()) {
            return mapper.toResult(existingPayment.get());
        }

        Payment payment = Payment.initiate(
                command.orderId(),
                command.amount(),
                command.paymentMethod()
        );

        Payment saved = paymentRepository.save(payment);
        return mapper.toResult(saved);
    }
}
