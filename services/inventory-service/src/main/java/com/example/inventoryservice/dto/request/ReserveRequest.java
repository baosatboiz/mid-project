package com.example.inventoryservice.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ReserveRequest {

    @NotBlank(message = "orderId is required")
    private String orderId;

    @Valid
    @NotEmpty(message = "items must not be empty")
    private List<ReservationItemRequest> items;

    private String note;
}
