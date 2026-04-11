package com.example.inventoryservice.infrastructure.persistence.repository;

import com.example.inventoryservice.domain.model.InventoryHistoryEventType;
import com.example.inventoryservice.infrastructure.persistence.entity.InventoryHistoryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataInventoryHistoryRepository extends JpaRepository<InventoryHistoryJpaEntity, UUID> {

    boolean existsByIdempotencyKeyAndEventType(String idempotencyKey, InventoryHistoryEventType eventType);
}
