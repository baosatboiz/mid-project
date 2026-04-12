package com.example.paymentservice.infrastructure.correlation;

import com.example.paymentservice.application.port.PaymentCorrelator;
import com.example.paymentservice.application.exception.ApplicationError;
import com.example.paymentservice.application.exception.ApplicationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;

import java.util.HashMap;
import java.util.Map;

/**
 * Triển khai PaymentCorrelator bằng cách gọi orchestration-service qua HTTP.
 *
 * Luồng theo analysis-and-design-ddd.md §3.2:
 *   Payment Service → Orchestration Service: payment-result correlation
 *
 * Internal orchestration API:
 *   POST {orchestrationUrl}/internal/v1/checkout/payment-result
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
    public void correlatePaymentResult(String orderId, boolean success, String transactionId, String reason) {
        String url = orchestrationServiceUrl + "/internal/v1/checkout/payment-result";

        Map<String, Object> body = new HashMap<>();
        body.put("orderId", orderId);
        body.put("success", success);
        body.put("transactionId", transactionId);
        body.put("reason", reason);

        log.info("Correlating payment-result to orchestration: orderId={}, success={}, transactionId={}",
                orderId, success, transactionId);

        try {
            restTemplate.postForEntity(url, body, Map.class);
        } catch (HttpClientErrorException exception) {
            if (exception.getStatusCode().value() == 404 || exception.getStatusCode().value() == 409) {
                throw new ApplicationException(ApplicationError.INVALID_PAYMENT_STATE, exception);
            }
            throw new ApplicationException(ApplicationError.CORRELATION_FAILED, exception);
        }

        log.info("Payment correlation successful: orderId={}", orderId);
    }
}
