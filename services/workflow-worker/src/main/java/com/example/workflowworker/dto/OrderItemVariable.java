package com.example.workflowworker.dto;

import java.math.BigDecimal;

public record OrderItemVariable(String productId, Long quantity, BigDecimal price) {
}
