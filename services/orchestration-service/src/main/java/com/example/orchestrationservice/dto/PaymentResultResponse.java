package com.example.orchestrationservice.dto;

public record PaymentResultResponse(
    String processInstanceId,
    String businessKey,
    String processDefinitionKey,
    String messageName,
    boolean correlated,
    String state
) {
}
