package com.example.workflowworker.dto;

import java.util.List;

public record InventoryReserveRequest(
        String orderId,
        List<InventoryReservationItemRequest> items,
        String note
) {
}
