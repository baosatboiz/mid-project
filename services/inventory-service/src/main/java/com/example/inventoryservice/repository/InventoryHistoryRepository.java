package com.example.inventoryservice.repository;

import com.example.inventoryservice.entity.InventoryHistory;
import com.example.inventoryservice.model.InventoryHistoryType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface InventoryHistoryRepository extends JpaRepository<InventoryHistory, UUID> {

    Page<InventoryHistory> findByProductId(String productId, Pageable pageable);

    Page<InventoryHistory> findByProductIdAndEventType(String productId, InventoryHistoryType eventType, Pageable pageable);
}
