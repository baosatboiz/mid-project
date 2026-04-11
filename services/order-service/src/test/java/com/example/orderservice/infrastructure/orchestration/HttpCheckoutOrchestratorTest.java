package com.example.orderservice.infrastructure.orchestration;

import com.example.orderservice.application.port.CheckoutItemPayload;
import com.example.orderservice.application.port.CheckoutStartPayload;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class HttpCheckoutOrchestratorTest {

    @Test
    void shouldPostCheckoutPayloadToOrchestrationService() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer mockServer = MockRestServiceServer.createServer(restTemplate);
        HttpCheckoutOrchestrator orchestrator = new HttpCheckoutOrchestrator(restTemplate, "http://orchestration-service:8086");

        mockServer.expect(requestTo("http://orchestration-service:8086/internal/v1/checkout/start"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andRespond(withSuccess());

        orchestrator.startCheckout(new CheckoutStartPayload(
                "order-1",
                "user-1",
                BigDecimal.TEN,
                List.of(new CheckoutItemPayload("P01", 1, BigDecimal.TEN))
        ));

        mockServer.verify();
    }
}
