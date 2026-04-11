package com.example.workflowworker.client;

import com.example.workflowworker.config.WorkflowWorkerProperties;
import com.example.workflowworker.dto.ApiResponse;
import com.example.workflowworker.dto.OrderStatusUpdateRequest;
import com.example.workflowworker.exception.TechnicalTaskException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

@Component
public class OrderServiceClient extends AbstractApiClient {

    private final String baseUrl;

    public OrderServiceClient(
            RestTemplateBuilder restTemplateBuilder,
            WorkflowWorkerProperties properties,
            ObjectMapper objectMapper
    ) {
        super(restTemplateBuilder, properties, objectMapper);
        this.baseUrl = properties.getOrderServiceBaseUrl();
    }

    public void updateStatus(String orderId, String status, String reason) {
        OrderStatusUpdateRequest request = new OrderStatusUpdateRequest(status, reason);
        HttpEntity<Object> entity = new HttpEntity<>(request, jsonHeaders());

        try {
            ResponseEntity<ApiResponse<Object>> response = restTemplate.exchange(
                    baseUrl + "/api/v1/orders/{id}/status",
                    HttpMethod.PATCH,
                    entity,
                    new ParameterizedTypeReference<>() {
                    },
                    orderId
            );

            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new TechnicalTaskException("Order service returned non-success status");
            }
        } catch (RestClientException exception) {
            throw new TechnicalTaskException("Order status update failed for order " + orderId, exception);
        }
    }
}
