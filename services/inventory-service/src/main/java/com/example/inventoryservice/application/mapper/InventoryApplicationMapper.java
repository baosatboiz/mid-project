package com.example.inventoryservice.application.mapper;

import com.example.inventoryservice.application.result.InventorySnapshotResult;
import com.example.inventoryservice.application.result.ReservationItemResult;
import com.example.inventoryservice.application.result.ReservationResult;
import com.example.inventoryservice.domain.model.InventoryItem;
import com.example.inventoryservice.domain.model.InventoryReservation;
import com.example.inventoryservice.domain.model.InventoryReservationItem;

public final class InventoryApplicationMapper {

    private InventoryApplicationMapper() {
    }

    public static InventorySnapshotResult toSnapshotResult(InventoryItem item) {
        return new InventorySnapshotResult(
            item.getProductId(),
            item.getAvailableStock(),
            item.getReservedStock(),
            item.totalStock(),
            item.isActive(),
            item.status(),
            item.getUpdatedAt()
        );
    }

    public static ReservationResult toReservationResult(InventoryReservation reservation) {
        return new ReservationResult(
            reservation.getReservationId(),
            reservation.getOrderId(),
            reservation.getStatus(),
            reservation.getItems().stream().map(InventoryApplicationMapper::toReservationItemResult).toList(),
            reservation.getNote(),
            reservation.getReleaseReason(),
            reservation.getReservedAt(),
            reservation.getConfirmedAt(),
            reservation.getReleasedAt(),
            reservation.getUpdatedAt()
        );
    }

    private static ReservationItemResult toReservationItemResult(InventoryReservationItem item) {
        return new ReservationItemResult(item.productId(), item.quantity());
    }
}
