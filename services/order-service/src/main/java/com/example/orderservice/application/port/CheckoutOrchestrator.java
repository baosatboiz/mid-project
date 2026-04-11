package com.example.orderservice.application.port;

public interface CheckoutOrchestrator {

    void startCheckout(CheckoutStartPayload payload);
}
