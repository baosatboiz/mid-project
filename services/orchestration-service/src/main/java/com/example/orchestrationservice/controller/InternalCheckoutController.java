package com.example.orchestrationservice.controller;

import com.example.orchestrationservice.dto.ApiResponse;
import com.example.orchestrationservice.dto.CheckoutStartRequest;
import com.example.orchestrationservice.dto.CheckoutStartResponse;
import com.example.orchestrationservice.dto.PaymentResultRequest;
import com.example.orchestrationservice.dto.PaymentResultResponse;
import com.example.orchestrationservice.service.CheckoutProcessService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/v1/checkout")
public class InternalCheckoutController {

    private final CheckoutProcessService checkoutProcessService;

    public InternalCheckoutController(CheckoutProcessService checkoutProcessService) {
        this.checkoutProcessService = checkoutProcessService;
    }

    @PostMapping("/start")
    public ResponseEntity<ApiResponse<CheckoutStartResponse>> startCheckout(
            @Valid @RequestBody CheckoutStartRequest request
    ) {
        CheckoutStartResponse response = checkoutProcessService.startCheckout(request);
        HttpStatus status = response.started() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(ApiResponse.success(response));
    }

    @PostMapping("/payment-result")
    public ResponseEntity<ApiResponse<PaymentResultResponse>> correlatePaymentResult(
            @Valid @RequestBody PaymentResultRequest request
    ) {
        PaymentResultResponse response = checkoutProcessService.correlatePaymentResult(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
