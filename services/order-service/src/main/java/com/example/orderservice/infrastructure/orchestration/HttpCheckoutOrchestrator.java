package com.example.orderservice.infrastructure.orchestration;

import com.example.orderservice.application.port.CheckoutOrchestrator;
import com.example.orderservice.application.port.CheckoutStartPayload;
import com.example.orderservice.infrastructure.orchestration.dto.CheckoutItemRequest;
import com.example.orderservice.infrastructure.orchestration.dto.CheckoutStartRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
@Slf4j
public class HttpCheckoutOrchestrator implements CheckoutOrchestrator {

    private final RestTemplate restTemplate;
    private final String orchestrationServiceUrl;

    public HttpCheckoutOrchestrator(
            RestTemplate restTemplate,
            @Value("${orchestration.service.url}") String orchestrationServiceUrl
    ) {
        this.restTemplate = restTemplate;
        this.orchestrationServiceUrl = orchestrationServiceUrl;
    }

    @Override
    public void startCheckout(CheckoutStartPayload payload) {
        CheckoutStartRequest request = new CheckoutStartRequest(
                payload.orderId(),
                payload.userId(),
                payload.totalAmount(),
                payload.items().stream()
                        .map(item -> new CheckoutItemRequest(item.productId(), item.quantity(), item.price()))
                        .toList()
        );

        try {
            restTemplate.postForEntity(
                    orchestrationServiceUrl + "/internal/v1/checkout/start",
                    request,
                    Object.class
            );
        } catch (RestClientException exception) {
            log.error("Failed to start checkout saga for order {}", payload.orderId(), exception);
            throw new IllegalStateException("Failed to start checkout saga", exception);
        }
    }
}
