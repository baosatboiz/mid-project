package com.example.orchestrationservice.dto;

public record CheckoutStartResponse(
    String processInstanceId,
    String businessKey,
    String processDefinitionKey,
    boolean started,
    String state
) {
}
