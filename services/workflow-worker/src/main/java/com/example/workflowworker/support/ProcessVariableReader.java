package com.example.workflowworker.support;

import com.example.workflowworker.dto.OrderItemVariable;
import com.example.workflowworker.exception.TechnicalTaskException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import org.camunda.bpm.client.task.ExternalTask;
import org.springframework.stereotype.Component;

@Component
public class ProcessVariableReader {

    private static final TypeReference<List<OrderItemVariable>> ORDER_ITEMS_TYPE = new TypeReference<>() {
    };

    private final ObjectMapper objectMapper;

    public ProcessVariableReader(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String getRequiredString(ExternalTask externalTask, String variableName) {
        Object value = externalTask.getVariable(variableName);
        if (value == null || value.toString().isBlank()) {
            throw new TechnicalTaskException("Missing process variable " + variableName);
        }
        return value.toString();
    }

    public String getOptionalString(ExternalTask externalTask, String variableName) {
        Object value = externalTask.getVariable(variableName);
        return value == null ? null : value.toString();
    }

    public BigDecimal getRequiredBigDecimal(ExternalTask externalTask, String variableName) {
        Object value = externalTask.getVariable(variableName);
        if (value == null) {
            throw new TechnicalTaskException("Missing process variable " + variableName);
        }
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        try {
            return new BigDecimal(value.toString());
        } catch (NumberFormatException exception) {
            throw new TechnicalTaskException("Invalid decimal process variable " + variableName, exception);
        }
    }

    public List<OrderItemVariable> getOrderItems(ExternalTask externalTask) {
        String orderItemsJson = getRequiredString(externalTask, "orderItemsJson");
        try {
            return objectMapper.readValue(orderItemsJson, ORDER_ITEMS_TYPE);
        } catch (JsonProcessingException exception) {
            throw new TechnicalTaskException("Cannot parse process variable orderItemsJson", exception);
        }
    }
}
