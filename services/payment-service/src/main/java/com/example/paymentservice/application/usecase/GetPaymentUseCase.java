package com.example.paymentservice.application.usecase;

import com.example.paymentservice.application.exception.ApplicationError;
import com.example.paymentservice.application.exception.ApplicationException;
import com.example.paymentservice.application.mapper.PaymentApplicationMapper;
import com.example.paymentservice.application.result.PaymentResult;
import com.example.paymentservice.domain.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use case tra cứu thông tin payment theo paymentId.
 * Endpoint: GET /api/v1/payments/{paymentId}
 */
@Service
@RequiredArgsConstructor
public class GetPaymentUseCase {

    private final PaymentRepository paymentRepository;
    private final PaymentApplicationMapper mapper;

    @Transactional(readOnly = true)
    public PaymentResult execute(String paymentId) {
        return paymentRepository.findById(paymentId)
                .map(mapper::toResult)
                .orElseThrow(() -> new ApplicationException(ApplicationError.PAYMENT_NOT_FOUND));
    }
}
