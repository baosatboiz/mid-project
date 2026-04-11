package com.example.orchestrationservice.service;

import com.example.orchestrationservice.dto.CheckoutStartRequest;
import com.example.orchestrationservice.dto.CheckoutStartResponse;
import com.example.orchestrationservice.dto.PaymentResultRequest;
import com.example.orchestrationservice.dto.PaymentResultResponse;
import com.example.orchestrationservice.exception.ProcessAlreadyRunningException;
import com.example.orchestrationservice.exception.ProcessNotFoundException;
import com.example.orchestrationservice.exception.ProcessNotWaitingForPaymentException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.camunda.bpm.engine.RepositoryService;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.runtime.MismatchingMessageCorrelationException;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.camunda.bpm.engine.repository.ProcessDefinition;
import org.camunda.bpm.engine.variable.Variables;
import org.springframework.stereotype.Service;

@Service
public class CheckoutProcessService {

    private static final String PROCESS_DEFINITION_KEY = "checkout_orchestration";
    private static final String PAYMENT_RESULT_MESSAGE = "PaymentResultReceived";
    private static final String DEFAULT_PAYMENT_TIMEOUT = "PT5M";

    private final RuntimeService runtimeService;
    private final RepositoryService repositoryService;
    private final ObjectMapper objectMapper;

    public CheckoutProcessService(
            RuntimeService runtimeService,
            RepositoryService repositoryService,
            ObjectMapper objectMapper
    ) {
        this.runtimeService = runtimeService;
        this.repositoryService = repositoryService;
        this.objectMapper = objectMapper;
    }

    public CheckoutStartResponse startCheckout(CheckoutStartRequest request) {
        ensureProcessDefinitionExists();

        List<ProcessInstance> activeInstances = findActiveInstances(request.orderId());
        if (activeInstances.size() > 1) {
            throw new ProcessAlreadyRunningException(request.orderId());
        }

        if (!activeInstances.isEmpty()) {
            ProcessInstance existingProcess = activeInstances.get(0);
            return new CheckoutStartResponse(
                    existingProcess.getProcessInstanceId(),
                    existingProcess.getBusinessKey(),
                    PROCESS_DEFINITION_KEY,
                    false,
                    "ACTIVE"
            );
        }

        ProcessInstance startedProcess = runtimeService.startProcessInstanceByKey(
                PROCESS_DEFINITION_KEY,
                request.orderId(),
                Variables.createVariables()
                        .putValue("orderId", request.orderId())
                        .putValue("userId", request.userId())
                        .putValue("totalAmount", request.totalAmount())
                        .putValue("orderItemsJson", toJson(request.items()))
                        .putValue("paymentTimeoutIso", DEFAULT_PAYMENT_TIMEOUT)
                        .putValue("paymentSuccess", null)
        );

        return new CheckoutStartResponse(
                startedProcess.getProcessInstanceId(),
                startedProcess.getBusinessKey(),
                PROCESS_DEFINITION_KEY,
                true,
                "ACTIVE"
        );
    }

    public PaymentResultResponse correlatePaymentResult(PaymentResultRequest request) {
        ensureProcessDefinitionExists();

        List<ProcessInstance> activeInstances = findActiveInstances(request.orderId());
        if (activeInstances.size() > 1) {
            throw new ProcessAlreadyRunningException(request.orderId());
        }
        if (activeInstances.isEmpty()) {
            throw new ProcessNotFoundException(request.orderId());
        }

        ProcessInstance activeProcess = activeInstances.get(0);
        if (!isWaitingForPayment(activeProcess.getId())) {
            throw new ProcessNotWaitingForPaymentException(request.orderId());
        }

        try {
            runtimeService.createMessageCorrelation(PAYMENT_RESULT_MESSAGE)
                    .processInstanceBusinessKey(request.orderId())
                    .setVariable("paymentSuccess", request.success())
                    .setVariable("paymentTransactionId", request.transactionId())
                    .setVariable("paymentReason", request.reason())
                    .correlateWithResult();
        } catch (MismatchingMessageCorrelationException exception) {
            throw new ProcessNotWaitingForPaymentException(request.orderId());
        }

        ProcessInstance processAfterCorrelation = runtimeService.createProcessInstanceQuery()
                .processInstanceId(activeProcess.getId())
                .singleResult();

        String state = processAfterCorrelation == null ? "COMPLETED" : "ACTIVE";

        return new PaymentResultResponse(
                activeProcess.getProcessInstanceId(),
                request.orderId(),
                PROCESS_DEFINITION_KEY,
                PAYMENT_RESULT_MESSAGE,
                true,
                state
        );
    }

    private List<ProcessInstance> findActiveInstances(String orderId) {
        return runtimeService.createProcessInstanceQuery()
                .processDefinitionKey(PROCESS_DEFINITION_KEY)
                .processInstanceBusinessKey(orderId)
                .active()
                .list();
    }

    private boolean isWaitingForPayment(String processInstanceId) {
        return runtimeService.createExecutionQuery()
                .processInstanceId(processInstanceId)
                .messageEventSubscriptionName(PAYMENT_RESULT_MESSAGE)
                .count() > 0;
    }

    private void ensureProcessDefinitionExists() {
        ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
                .processDefinitionKey(PROCESS_DEFINITION_KEY)
                .latestVersion()
                .singleResult();

        if (processDefinition == null) {
            throw new IllegalStateException("Process definition checkout_orchestration is not deployed");
        }
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Cannot serialize order items", exception);
        }
    }
}
