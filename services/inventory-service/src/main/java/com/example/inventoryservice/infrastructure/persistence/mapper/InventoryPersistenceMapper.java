package com.example.inventoryservice.infrastructure.persistence.mapper;

import com.example.inventoryservice.domain.model.InventoryHistory;
import com.example.inventoryservice.domain.model.InventoryItem;
import com.example.inventoryservice.domain.model.InventoryReservation;
import com.example.inventoryservice.domain.model.InventoryReservationItem;
import com.example.inventoryservice.infrastructure.persistence.entity.InventoryHistoryJpaEntity;
import com.example.inventoryservice.infrastructure.persistence.entity.InventoryItemJpaEntity;
import com.example.inventoryservice.infrastructure.persistence.entity.InventoryReservationItemJpaEntity;
import com.example.inventoryservice.infrastructure.persistence.entity.InventoryReservationJpaEntity;

import java.util.List;

public final class InventoryPersistenceMapper {

    private InventoryPersistenceMapper() {
    }

    public static InventoryItem toDomain(InventoryItemJpaEntity entity) {
        return InventoryItem.reconstitute(
            entity.getProductId(),
            valueOrZero(entity.getAvailableStock()),
            valueOrZero(entity.getReservedStock()),
            entity.isActive(),
            entity.getVersion(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }

    public static InventoryItemJpaEntity toJpa(InventoryItem domain) {
        InventoryItemJpaEntity entity = new InventoryItemJpaEntity();
        entity.setProductId(domain.getProductId());
        entity.setAvailableStock(domain.getAvailableStock());
        entity.setReservedStock(domain.getReservedStock());
        entity.setActive(domain.isActive());
        entity.setVersion(domain.getVersion());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        return entity;
    }

    public static InventoryReservation toDomain(InventoryReservationJpaEntity entity) {
        return InventoryReservation.reconstitute(
            entity.getReservationId(),
            entity.getOrderId(),
            entity.getStatus(),
            entity.getNote(),
            entity.getReleaseReason(),
            entity.getReservedAt(),
            entity.getConfirmedAt(),
            entity.getReleasedAt(),
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getItems().stream().map(InventoryPersistenceMapper::toDomain).toList()
        );
    }

    public static InventoryReservationJpaEntity toJpa(InventoryReservation domain) {
        InventoryReservationJpaEntity entity = new InventoryReservationJpaEntity();
        entity.setReservationId(domain.getReservationId());
        entity.setOrderId(domain.getOrderId());
        entity.setStatus(domain.getStatus());
        entity.setNote(domain.getNote());
        entity.setReleaseReason(domain.getReleaseReason());
        entity.setReservedAt(domain.getReservedAt());
        entity.setConfirmedAt(domain.getConfirmedAt());
        entity.setReleasedAt(domain.getReleasedAt());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());

        List<InventoryReservationItemJpaEntity> items = domain.getItems().stream()
            .map(item -> toJpa(item, entity))
            .toList();
        entity.setItems(items);
        return entity;
    }

    public static InventoryHistoryJpaEntity toJpa(InventoryHistory domain) {
        InventoryHistoryJpaEntity entity = new InventoryHistoryJpaEntity();
        entity.setHistoryId(domain.historyId());
        entity.setProductId(domain.productId());
        entity.setEventType(domain.eventType());
        entity.setDelta(domain.delta());
        entity.setSource(domain.source());
        entity.setIdempotencyKey(domain.idempotencyKey());
        entity.setCreatedAt(domain.createdAt());
        return entity;
    }

    private static InventoryReservationItem toDomain(InventoryReservationItemJpaEntity entity) {
        return new InventoryReservationItem(
            entity.getReservationItemId(),
            entity.getProductId(),
            valueOrZero(entity.getQuantity()),
            entity.getCreatedAt()
        );
    }

    private static InventoryReservationItemJpaEntity toJpa(
        InventoryReservationItem domain,
        InventoryReservationJpaEntity reservation
    ) {
        InventoryReservationItemJpaEntity entity = new InventoryReservationItemJpaEntity();
        entity.setReservationItemId(domain.reservationItemId());
        entity.setReservation(reservation);
        entity.setProductId(domain.productId());
        entity.setQuantity(domain.quantity());
        entity.setCreatedAt(domain.createdAt());
        return entity;
    }

    private static long valueOrZero(Long value) {
        return value == null ? 0L : value;
    }
}
