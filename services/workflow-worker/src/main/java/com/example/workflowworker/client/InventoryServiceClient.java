package com.example.workflowworker.client;

import com.example.workflowworker.config.WorkflowWorkerProperties;
import com.example.workflowworker.dto.ApiResponse;
import com.example.workflowworker.dto.InventoryConfirmRequest;
import com.example.workflowworker.dto.InventoryReleaseRequest;
import com.example.workflowworker.dto.InventoryReservationItemRequest;
import com.example.workflowworker.dto.InventoryReserveRequest;
import com.example.workflowworker.dto.OrderItemVariable;
import com.example.workflowworker.exception.BusinessTaskException;
import com.example.workflowworker.exception.TechnicalTaskException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Component
public class InventoryServiceClient extends AbstractApiClient {

    private static final int INVENTORY_NOT_FOUND = 4040;
    private static final int INSUFFICIENT_STOCK = 4001;

    private final String baseUrl;

    public InventoryServiceClient(
            RestTemplateBuilder restTemplateBuilder,
            WorkflowWorkerProperties properties,
            ObjectMapper objectMapper
    ) {
        super(restTemplateBuilder, properties, objectMapper);
        this.baseUrl = properties.getInventoryServiceBaseUrl();
    }

    public void reserve(String orderId, List<OrderItemVariable> items) {
        List<InventoryReservationItemRequest> reservationItems = items.stream()
                .map(item -> new InventoryReservationItemRequest(item.productId(), item.quantity()))
                .collect(Collectors.toList());

        InventoryReserveRequest request = new InventoryReserveRequest(
                orderId,
                reservationItems,
                "Reserved by workflow-worker"
        );

        try {
            exchangeWithIdempotency(
                    "/api/v1/inventory/reserve",
                    HttpMethod.POST,
                    orderId,
                    request
            );
        } catch (RestClientResponseException exception) {
            ApiResponse<Object> error = parseErrorBody(exception.getResponseBodyAsString());
            Integer errorCode = error == null ? null : error.code();
            if (Integer.valueOf(INSUFFICIENT_STOCK).equals(errorCode)
                    || Integer.valueOf(INVENTORY_NOT_FOUND).equals(errorCode)) {
                throw new BusinessTaskException(
                        "INVENTORY_RESERVE_FAILED",
                        resolveErrorMessage(error, "Inventory reservation failed")
                );
            }
            throw new TechnicalTaskException("Inventory reserve call failed for order " + orderId, exception);
        } catch (RestClientException exception) {
            throw new TechnicalTaskException("Inventory reserve call failed for order " + orderId, exception);
        }
    }

    public void confirm(String orderId) {
        try {
            exchangeWithIdempotency(
                    "/api/v1/inventory/confirm",
                    HttpMethod.POST,
                    orderId,
                    new InventoryConfirmRequest(orderId)
            );
        } catch (RestClientException exception) {
            throw new TechnicalTaskException("Inventory confirm call failed for order " + orderId, exception);
        }
    }

    public void release(String orderId, String reason) {
        try {
            exchangeWithIdempotency(
                    "/api/v1/inventory/release",
                    HttpMethod.POST,
                    orderId,
                    new InventoryReleaseRequest(orderId, reason)
            );
        } catch (RestClientException exception) {
            throw new TechnicalTaskException("Inventory release call failed for order " + orderId, exception);
        }
    }

    private void exchangeWithIdempotency(String path, HttpMethod method, String orderId, Object body) {
        HttpHeaders headers = jsonHeaders();
        headers.set("Idempotency-Key", orderId);

        HttpEntity<Object> entity = new HttpEntity<>(body, headers);
        ResponseEntity<ApiResponse<Object>> response = restTemplate.exchange(
                baseUrl + path,
                method,
                entity,
                new ParameterizedTypeReference<>() {
                }
        );

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new TechnicalTaskException("Inventory service returned non-success status");
        }
    }
}
