package com.example.inventoryservice.domain.model;

import com.example.inventoryservice.domain.exception.InvalidReservationStateException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class InventoryReservation {

    private final UUID reservationId;
    private final String orderId;
    private ReservationStatus status;
    private final String note;
    private String releaseReason;
    private final LocalDateTime reservedAt;
    private LocalDateTime confirmedAt;
    private LocalDateTime releasedAt;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    private final List<InventoryReservationItem> items;

    private InventoryReservation(
        UUID reservationId,
        String orderId,
        ReservationStatus status,
        String note,
        String releaseReason,
        LocalDateTime reservedAt,
        LocalDateTime confirmedAt,
        LocalDateTime releasedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<InventoryReservationItem> items
    ) {
        this.reservationId = reservationId;
        this.orderId = orderId;
        this.status = status;
        this.note = note;
        this.releaseReason = releaseReason;
        this.reservedAt = reservedAt;
        this.confirmedAt = confirmedAt;
        this.releasedAt = releasedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.items = new ArrayList<>(items);
    }

    public static InventoryReservation create(
        String orderId,
        String note,
        LocalDateTime reservedAt,
        List<InventoryReservationItem> items
    ) {
        return new InventoryReservation(
            null,
            orderId,
            ReservationStatus.RESERVED,
            note,
            null,
            reservedAt,
            null,
            null,
            null,
            null,
            items
        );
    }

    public static InventoryReservation reconstitute(
        UUID reservationId,
        String orderId,
        ReservationStatus status,
        String note,
        String releaseReason,
        LocalDateTime reservedAt,
        LocalDateTime confirmedAt,
        LocalDateTime releasedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<InventoryReservationItem> items
    ) {
        return new InventoryReservation(
            reservationId,
            orderId,
            status,
            note,
            releaseReason,
            reservedAt,
            confirmedAt,
            releasedAt,
            createdAt,
            updatedAt,
            items
        );
    }

    public void confirm(LocalDateTime confirmedAt) {
        if (status == ReservationStatus.CONFIRMED) {
            return;
        }
        if (status != ReservationStatus.RESERVED) {
            throw new InvalidReservationStateException(orderId, status.name());
        }

        status = ReservationStatus.CONFIRMED;
        this.confirmedAt = confirmedAt;
    }

    public void release(LocalDateTime releasedAt, String releaseReason) {
        if (status == ReservationStatus.RELEASED) {
            return;
        }
        if (status != ReservationStatus.RESERVED) {
            throw new InvalidReservationStateException(orderId, status.name());
        }

        status = ReservationStatus.RELEASED;
        this.releasedAt = releasedAt;
        this.releaseReason = releaseReason;
    }

    public UUID getReservationId() {
        return reservationId;
    }

    public String getOrderId() {
        return orderId;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public String getNote() {
        return note;
    }

    public String getReleaseReason() {
        return releaseReason;
    }

    public LocalDateTime getReservedAt() {
        return reservedAt;
    }

    public LocalDateTime getConfirmedAt() {
        return confirmedAt;
    }

    public LocalDateTime getReleasedAt() {
        return releasedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<InventoryReservationItem> getItems() {
        return List.copyOf(items);
    }
}
