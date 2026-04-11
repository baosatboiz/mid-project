package com.example.inventoryservice.interfaces.rest.dto.request;

import jakarta.validation.constraints.NotBlank;

public class ReleaseRequest {

    @NotBlank(message = "orderId is required")
    private String orderId;

    private String reason;

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
