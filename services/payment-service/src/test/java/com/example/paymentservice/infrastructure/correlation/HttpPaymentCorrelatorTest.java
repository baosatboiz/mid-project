package com.example.paymentservice.infrastructure.correlation;

import com.example.paymentservice.application.exception.ApplicationException;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

class HttpPaymentCorrelatorTest {

    @Test
    void correlatePaymentResult_whenOrchestrationReturnsNotFound_mapsToPaymentConflict() {
        RestTemplate restTemplate = mock(RestTemplate.class);
        doThrow(HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", null, null, null))
                .when(restTemplate)
                .postForEntity(any(String.class), any(Map.class), any(Class.class));

        HttpPaymentCorrelator correlator = new HttpPaymentCorrelator(restTemplate);
        ReflectionTestUtils.setField(correlator, "orchestrationServiceUrl", "http://orchestration-service:8086");

        ApplicationException exception = assertThrows(ApplicationException.class, () ->
            correlator.correlatePaymentResult("ord-1", true, "tx-1", null)
        );

        assertEquals("Invalid payment state for this operation", exception.getMessage());
    }

    @Test
    void correlatePaymentResult_whenOrchestrationSucceeds_returnsNormally() {
        RestTemplate restTemplate = mock(RestTemplate.class);
        org.mockito.Mockito.when(restTemplate.postForEntity(any(String.class), any(Map.class), any(Class.class)))
                .thenReturn(ResponseEntity.ok(Map.of()));

        HttpPaymentCorrelator correlator = new HttpPaymentCorrelator(restTemplate);
        ReflectionTestUtils.setField(correlator, "orchestrationServiceUrl", "http://orchestration-service:8086");

        correlator.correlatePaymentResult("ord-1", true, "tx-1", null);
    }
}