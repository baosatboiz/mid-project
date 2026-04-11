package com.example.orchestrationservice;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.orchestrationservice.dto.ApiResponse;
import com.example.orchestrationservice.dto.CheckoutItemRequest;
import com.example.orchestrationservice.dto.CheckoutStartRequest;
import com.example.orchestrationservice.dto.CheckoutStartResponse;
import com.example.orchestrationservice.dto.PaymentResultRequest;
import com.example.orchestrationservice.dto.PaymentResultResponse;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import org.camunda.bpm.engine.RepositoryService;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.repository.ProcessDefinition;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OrchestrationServiceApplicationTests {

    private static final String PROCESS_KEY = "checkout_orchestration";
    private static final String PAYMENT_MESSAGE = "PaymentResultReceived";

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private RuntimeService runtimeService;

    @AfterEach
    void cleanupInstances() {
        runtimeService.createProcessInstanceQuery().list().forEach(
                instance -> runtimeService.deleteProcessInstance(instance.getId(), "test cleanup")
        );
    }

    @Test
    void contextLoadsWithCamundaEngine() {
        assertThat(repositoryService).isNotNull();
        assertThat(runtimeService).isNotNull();
    }

    @Test
    void deploysCheckoutProcessDefinition() {
        ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
                .processDefinitionKey(PROCESS_KEY)
                .latestVersion()
                .singleResult();

        assertThat(processDefinition).isNotNull();
        assertThat(processDefinition.getKey()).isEqualTo(PROCESS_KEY);
    }

    @Test
    void startCheckoutStartsNewProcess() {
        ResponseEntity<ApiResponse<CheckoutStartResponse>> response = exchange(
                "/internal/v1/checkout/start",
                HttpMethod.POST,
                defaultStartRequest(),
                new ParameterizedTypeReference<>() {
                }
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().result()).isNotNull();
        assertThat(response.getBody().result().started()).isTrue();
        assertThat(response.getBody().result().processDefinitionKey()).isEqualTo(PROCESS_KEY);
        assertThat(activeProcessCount("ORDER-001")).isEqualTo(1);
    }

    @Test
    void startCheckoutIsIdempotentForExistingActiveProcess() {
        exchange(
                "/internal/v1/checkout/start",
                HttpMethod.POST,
                defaultStartRequest(),
                new ParameterizedTypeReference<ApiResponse<CheckoutStartResponse>>() {
                }
        );

        ResponseEntity<ApiResponse<CheckoutStartResponse>> secondResponse = exchange(
                "/internal/v1/checkout/start",
                HttpMethod.POST,
                defaultStartRequest(),
                new ParameterizedTypeReference<>() {
                }
        );

        assertThat(secondResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(secondResponse.getBody()).isNotNull();
        assertThat(secondResponse.getBody().result()).isNotNull();
        assertThat(secondResponse.getBody().result().started()).isFalse();
        assertThat(activeProcessCount("ORDER-001")).isEqualTo(1);
    }

    @Test
    void correlatePaymentResultReturnsNotFoundWhenProcessDoesNotExist() {
        ResponseEntity<ApiResponse<PaymentResultResponse>> response = exchange(
                "/internal/v1/checkout/payment-result",
                HttpMethod.POST,
                new PaymentResultRequest("ORDER-404", true, "TXN-404", null),
                new ParameterizedTypeReference<>() {
                }
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().code()).isEqualTo(4040);
    }

    @Test
    void correlatePaymentResultReturnsConflictWhenProcessIsNotWaitingForPayment() {
        exchange(
                "/internal/v1/checkout/start",
                HttpMethod.POST,
                defaultStartRequest(),
                new ParameterizedTypeReference<ApiResponse<CheckoutStartResponse>>() {
                }
        );

        ResponseEntity<ApiResponse<PaymentResultResponse>> response = exchange(
                "/internal/v1/checkout/payment-result",
                HttpMethod.POST,
                new PaymentResultRequest("ORDER-001", true, "TXN-001", null),
                new ParameterizedTypeReference<>() {
                }
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().code()).isEqualTo(4091);
    }

    @Test
    void correlatePaymentResultSucceedsWhenProcessWaitsForMessage() {
        runtimeService.createProcessInstanceByKey(PROCESS_KEY)
                .businessKey("ORDER-WAIT")
                .setVariable("orderId", "ORDER-WAIT")
                .setVariable("userId", "user-01")
                .setVariable("totalAmount", BigDecimal.valueOf(199000))
                .setVariable("orderItemsJson", "[{\"productId\":\"P01\",\"quantity\":2,\"price\":99500}]")
                .setVariable("paymentTimeoutIso", "PT5M")
                .startBeforeActivity("Event_WaitForPaymentMessage")
                .execute();

        assertThat(paymentMessageSubscriptionCount("ORDER-WAIT")).isEqualTo(1);

        ResponseEntity<ApiResponse<PaymentResultResponse>> response = exchange(
                "/internal/v1/checkout/payment-result",
                HttpMethod.POST,
                new PaymentResultRequest("ORDER-WAIT", true, "TXN-WAIT", null),
                new ParameterizedTypeReference<>() {
                }
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().result()).isNotNull();
        assertThat(response.getBody().result().correlated()).isTrue();
        assertThat(response.getBody().result().messageName()).isEqualTo(PAYMENT_MESSAGE);
        assertThat(paymentMessageSubscriptionCount("ORDER-WAIT")).isEqualTo(0);
    }

    @Test
    void exposesCamundaRestAndWebappRoutes() {
        ResponseEntity<String> restVersionResponse = restTemplate.getForEntity(
                baseUri("/engine-rest/version"),
                String.class
        );
        ResponseEntity<String> webappResponse = restTemplate.getForEntity(
                baseUri("/camunda"),
                String.class
        );

        assertThat(restVersionResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(webappResponse.getStatusCode().is4xxClientError()).isFalse();
        assertThat(webappResponse.getStatusCode().is5xxServerError()).isFalse();
    }

    private CheckoutStartRequest defaultStartRequest() {
        return new CheckoutStartRequest(
                "ORDER-001",
                "user-01",
                BigDecimal.valueOf(199000),
                List.of(new CheckoutItemRequest("P01", 2, BigDecimal.valueOf(99500)))
        );
    }

    private long activeProcessCount(String businessKey) {
        return runtimeService.createProcessInstanceQuery()
                .processDefinitionKey(PROCESS_KEY)
                .processInstanceBusinessKey(businessKey)
                .active()
                .count();
    }

    private long paymentMessageSubscriptionCount(String businessKey) {
        ProcessInstance processInstance = runtimeService.createProcessInstanceQuery()
                .processDefinitionKey(PROCESS_KEY)
                .processInstanceBusinessKey(businessKey)
                .active()
                .singleResult();

        assertThat(processInstance).isNotNull();

        return runtimeService.createExecutionQuery()
                .processInstanceId(processInstance.getId())
                .messageEventSubscriptionName(PAYMENT_MESSAGE)
                .count();
    }

    private URI baseUri(String path) {
        return URI.create("http://localhost:" + port + path);
    }

    private <T> ResponseEntity<T> exchange(
            String path,
            HttpMethod method,
            Object body,
            ParameterizedTypeReference<T> responseType
    ) {
        HttpEntity<Object> requestEntity = new HttpEntity<>(body);
        return restTemplate.exchange(baseUri(path), method, requestEntity, responseType);
    }
}
