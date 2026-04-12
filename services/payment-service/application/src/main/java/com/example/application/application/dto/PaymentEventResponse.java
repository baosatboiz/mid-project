package com.example.application.application.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.OffsetDateTime;

@Getter
@Builder
public class PaymentEventResponse {
    private String eventType;
    private String description;
    private OffsetDateTime createdAt;
}
