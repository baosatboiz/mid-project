package com.example.paymentservice.infrastructure.correlation;

import com.example.paymentservice.application.port.PaymentCorrelator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * Triển khai PaymentCorrelator bằng cách gọi Camunda REST API qua HTTP.
 *
 * Luồng theo analysis-and-design-ddd.md §3.2:
 *   Payment Service → P->C: Message Correlation (payment-message)
 *
 * Camunda 7 Message Correlation API:
 *   POST {orchestrationUrl}/engine-rest/message
 *   Body: {
 *     "messageName": "payment-message",
 *     "businessKey": "{orderId}",
 *     "processVariables": {
 *       "paymentSuccess": { "value": true/false, "type": "Boolean" },
 *       "paymentId":      { "value": "pay_xxx",  "type": "String"  }
 *     }
 *   }
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class HttpPaymentCorrelator implements PaymentCorrelator {

    private final RestTemplate restTemplate;

    @Value("${orchestration.service.url}")
    private String orchestrationServiceUrl;

    private static final String MESSAGE_NAME = "payment-message";

    @Override
    public void correlatePaymentResult(String orderId, String paymentId, boolean success) {
        String url = orchestrationServiceUrl + "/engine-rest/message";

        Map<String, Object> body = new HashMap<>();
        body.put("messageName", MESSAGE_NAME);
        body.put("businessKey", orderId);

        Map<String, Object> processVariables = new HashMap<>();
        processVariables.put("paymentSuccess", Map.of("value", success, "type", "Boolean"));
        processVariables.put("paymentId", Map.of("value", paymentId, "type", "String"));
        body.put("processVariables", processVariables);

        log.info("Correlating payment-message to Camunda: orderId={}, paymentId={}, success={}",
                orderId, paymentId, success);

        restTemplate.postForEntity(url, body, Map.class);

        log.info("Payment correlation successful: orderId={}", orderId);
    }
}
