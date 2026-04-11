package com.example.application.infrastructure.camunda;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * Client gửi kết quả thanh toán sang orchestration-service để correlate message vào Camunda.
 *
 * Theo thiết kế DDD (analysis-and-design-ddd.md §3.2):
 *   payment-service → POST /internal/v1/checkout/payment-result → orchestration-service
 *   orchestration-service dùng Camunda Java API để correlate message "PaymentResultReceived"
 *
 * KHÔNG gọi thẳng Camunda REST API vì:
 *   1. Tên message phải khớp chính xác: "PaymentResultReceived" (PascalCase)
 *   2. orchestration-service kiểm tra trạng thái process trước khi correlate
 */
@Component
@Slf4j
public class CamundaClient {

    private final RestTemplate restTemplate;
    private final String orchestrationUrl;

    public CamundaClient(
            @Value("${ORCHESTRATION_SERVICE_URL:http://orchestration-service:8086}") String baseUrl
    ) {
        this.restTemplate = new RestTemplate();
        // Gọi internal API của orchestration-service, không phải Camunda REST trực tiếp
        this.orchestrationUrl = baseUrl + "/internal/v1/checkout/payment-result";
    }

    public void correlatePaymentResult(String orderId, boolean success) {
        log.info("Sending payment result to orchestration-service for order {}: success={}", orderId, success);

        Map<String, Object> request = new HashMap<>();
        request.put("orderId", orderId);
        request.put("success", success);
        request.put("transactionId", success ? "txn_" + orderId.substring(0, 8) : null);
        request.put("reason", success ? null : "Payment declined");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

        try {
            restTemplate.postForEntity(orchestrationUrl, entity, String.class);
            log.info("Successfully sent payment result to orchestration-service for order {}", orderId);
        } catch (Exception e) {
            log.error("Failed to send payment result to orchestration-service for order {}: {}", orderId, e.getMessage());
            // Throw để payment mock-result endpoint trả 500, caller biết có lỗi
            throw new RuntimeException("Failed to correlate payment result: " + e.getMessage(), e);
        }
    }
}
