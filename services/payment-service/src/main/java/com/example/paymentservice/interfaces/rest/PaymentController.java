package com.example.paymentservice.interfaces.rest;

import com.example.paymentservice.application.result.PaymentResult;
import com.example.paymentservice.application.usecase.GetPaymentUseCase;
import com.example.paymentservice.application.usecase.InitiatePaymentUseCase;
import com.example.paymentservice.application.usecase.MockPaymentResultUseCase;
import com.example.paymentservice.interfaces.rest.dto.ApiResponse;
import com.example.paymentservice.interfaces.rest.dto.InitiatePaymentRequest;
import com.example.paymentservice.interfaces.rest.dto.MockPaymentResultRequest;
import com.example.paymentservice.interfaces.rest.dto.PaymentResponse;
import com.example.paymentservice.interfaces.rest.mapper.PaymentRestMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller cho Payment Management Context.
 *
 * API Contract (theo payment-service.yaml và analysis-and-design-ddd.md §3.1):
 *   POST /api/v1/payments/initiate   → 201  Khởi tạo payment (PENDING)
 *   POST /api/v1/payments/mock-result → 200  Giả lập callback kết quả + correlate Saga
 *   GET  /api/v1/payments/{paymentId} → 200  Tra cứu giao dịch
 */
@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final InitiatePaymentUseCase initiatePaymentUseCase;
    private final MockPaymentResultUseCase mockPaymentResultUseCase;
    private final GetPaymentUseCase getPaymentUseCase;
    private final PaymentRestMapper paymentRestMapper;

    /**
     * Khởi tạo payment cho một order.
     * Được gọi bởi Workflow Worker thông qua topic [initiate-payment].
     */
    @PostMapping("/initiate")
    public ResponseEntity<ApiResponse<PaymentResponse>> initiatePayment(
            @Valid @RequestBody InitiatePaymentRequest request
    ) {
        PaymentResult result = initiatePaymentUseCase.execute(paymentRestMapper.toCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(paymentRestMapper.toResponse(result)));
    }

    /**
     * Giả lập callback kết quả từ payment gateway.
     * Sau khi xử lý sẽ correlate "payment-message" về Camunda Orchestrator.
     */
    @PostMapping("/mock-result")
    public ResponseEntity<ApiResponse<PaymentResponse>> mockPaymentResult(
            @Valid @RequestBody MockPaymentResultRequest request
    ) {
        PaymentResult result = mockPaymentResultUseCase.execute(paymentRestMapper.toCommand(request));
        return ResponseEntity.ok(ApiResponse.success(paymentRestMapper.toResponse(result)));
    }

    /**
     * Tra cứu thông tin giao dịch thanh toán theo paymentId.
     */
    @GetMapping("/{paymentId}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPayment(
            @PathVariable String paymentId
    ) {
        PaymentResult result = getPaymentUseCase.execute(paymentId);
        return ResponseEntity.ok(ApiResponse.success(paymentRestMapper.toResponse(result)));
    }
}
