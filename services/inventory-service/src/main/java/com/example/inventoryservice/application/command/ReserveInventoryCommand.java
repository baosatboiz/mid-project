package com.example.inventoryservice.application.command;

import java.util.List;

public record ReserveInventoryCommand(
    String idempotencyKey,
    String orderId,
    List<ReservationItemCommand> items,
    String note
) {
}
