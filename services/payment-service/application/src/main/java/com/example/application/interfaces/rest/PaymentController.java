package com.example.application.interfaces.rest;

import com.example.application.application.dto.ApiResponse;
import com.example.application.application.dto.InitiatePaymentRequest;
import com.example.application.application.dto.MockPaymentResultRequest;
import com.example.application.application.dto.PaymentDetailResponse;
import com.example.application.application.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/initiate")
    public ResponseEntity<ApiResponse<PaymentDetailResponse>> initiate(@Valid @RequestBody InitiatePaymentRequest request) {
        PaymentDetailResponse result = paymentService.initiate(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(success(result));
    }

    @PostMapping("/mock-result")
    public ResponseEntity<ApiResponse<PaymentDetailResponse>> mockResult(@Valid @RequestBody MockPaymentResultRequest request) {
        PaymentDetailResponse result = paymentService.mockResult(request);
        return ResponseEntity.ok(success(result));
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<ApiResponse<PaymentDetailResponse>> getPayment(@PathVariable String paymentId) {
        PaymentDetailResponse result = paymentService.getPayment(paymentId);
        return ResponseEntity.ok(success(result));
    }

    private <T> ApiResponse<T> success(T result) {
        return ApiResponse.<T>builder()
            .code(1000)
            .message("Operation successful")
            .result(result)
            .build();
    }
}
