package com.example.inventoryservice.domain.repository;

import com.example.inventoryservice.domain.model.InventoryHistory;
import com.example.inventoryservice.domain.model.InventoryHistoryEventType;

import java.util.List;

public interface InventoryHistoryRepository {

    boolean existsByIdempotencyKeyAndEventType(String idempotencyKey, InventoryHistoryEventType eventType);

    List<InventoryHistory> saveAll(List<InventoryHistory> histories);
}
