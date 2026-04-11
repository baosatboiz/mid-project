package com.example.inventoryservice.domain.repository;

import com.example.inventoryservice.domain.model.InventoryItem;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface InventoryItemRepository {

    Optional<InventoryItem> findById(String productId);

    List<InventoryItem> findAllByProductIdsForUpdate(Collection<String> productIds);

    List<InventoryItem> saveAll(List<InventoryItem> items);
}
