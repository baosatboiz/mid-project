package com.example.inventoryservice.interfaces.rest.dto.request;

import jakarta.validation.constraints.NotBlank;

public class ConfirmRequest {

    @NotBlank(message = "orderId is required")
    private String orderId;

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
}
