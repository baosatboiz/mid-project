package com.example.workflowworker.client;

import com.example.workflowworker.config.WorkflowWorkerProperties;
import com.example.workflowworker.dto.ApiResponse;
import com.example.workflowworker.dto.PaymentInitiateRequest;
import com.example.workflowworker.dto.PaymentInitiationResult;
import com.example.workflowworker.exception.TechnicalTaskException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.Map;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

@Component
public class PaymentServiceClient extends AbstractApiClient {

    private final String baseUrl;

    public PaymentServiceClient(
            RestTemplateBuilder restTemplateBuilder,
            WorkflowWorkerProperties properties,
            ObjectMapper objectMapper
    ) {
        super(restTemplateBuilder, properties, objectMapper);
        this.baseUrl = properties.getPaymentServiceBaseUrl();
    }

    public PaymentInitiationResult initiate(String orderId, String userId, BigDecimal amount, String paymentMethod) {
        PaymentInitiateRequest request = new PaymentInitiateRequest(orderId, userId, amount, paymentMethod);
        HttpEntity<Object> entity = new HttpEntity<>(request, jsonHeaders());

        try {
            ResponseEntity<ApiResponse<Map<String, Object>>> response = restTemplate.exchange(
                    baseUrl + "/api/v1/payments/initiate",
                    org.springframework.http.HttpMethod.POST,
                    entity,
                    new ParameterizedTypeReference<>() {
                    }
            );

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null || response.getBody().result() == null) {
                throw new TechnicalTaskException("Payment service returned an invalid response");
            }

            Map<String, Object> result = response.getBody().result();
            Object paymentId = result.get("paymentId");
            Object status = result.get("status");

            if (paymentId == null || status == null) {
                throw new TechnicalTaskException("Payment service response is missing paymentId or status");
            }

            return new PaymentInitiationResult(paymentId.toString(), status.toString());
        } catch (RestClientException exception) {
            throw new TechnicalTaskException("Payment initiation failed for order " + orderId, exception);
        }
    }
}
