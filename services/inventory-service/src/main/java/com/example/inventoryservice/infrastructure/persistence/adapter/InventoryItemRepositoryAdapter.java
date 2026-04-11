package com.example.inventoryservice.infrastructure.persistence.adapter;

import com.example.inventoryservice.domain.model.InventoryItem;
import com.example.inventoryservice.domain.repository.InventoryItemRepository;
import com.example.inventoryservice.infrastructure.persistence.mapper.InventoryPersistenceMapper;
import com.example.inventoryservice.infrastructure.persistence.repository.SpringDataInventoryItemRepository;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Component
public class InventoryItemRepositoryAdapter implements InventoryItemRepository {

    private final SpringDataInventoryItemRepository repository;

    public InventoryItemRepositoryAdapter(SpringDataInventoryItemRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<InventoryItem> findById(String productId) {
        return repository.findById(productId).map(InventoryPersistenceMapper::toDomain);
    }

    @Override
    public List<InventoryItem> findAllByProductIdsForUpdate(Collection<String> productIds) {
        return repository.findAllByProductIdsForUpdate(productIds).stream()
            .map(InventoryPersistenceMapper::toDomain)
            .toList();
    }

    @Override
    public List<InventoryItem> saveAll(List<InventoryItem> items) {
        return repository.saveAll(items.stream().map(InventoryPersistenceMapper::toJpa).toList()).stream()
            .map(InventoryPersistenceMapper::toDomain)
            .toList();
    }
}
