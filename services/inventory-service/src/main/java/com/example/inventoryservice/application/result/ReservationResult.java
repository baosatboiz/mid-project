package com.example.inventoryservice.application.result;

import com.example.inventoryservice.domain.model.ReservationStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ReservationResult(
    UUID reservationId,
    String orderId,
    ReservationStatus status,
    List<ReservationItemResult> items,
    String note,
    String releaseReason,
    LocalDateTime reservedAt,
    LocalDateTime confirmedAt,
    LocalDateTime releasedAt,
    LocalDateTime updatedAt
) {
}
