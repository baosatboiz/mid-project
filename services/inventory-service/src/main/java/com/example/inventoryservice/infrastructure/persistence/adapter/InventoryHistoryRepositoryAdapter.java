package com.example.inventoryservice.infrastructure.persistence.adapter;

import com.example.inventoryservice.domain.model.InventoryHistory;
import com.example.inventoryservice.domain.model.InventoryHistoryEventType;
import com.example.inventoryservice.domain.repository.InventoryHistoryRepository;
import com.example.inventoryservice.infrastructure.persistence.mapper.InventoryPersistenceMapper;
import com.example.inventoryservice.infrastructure.persistence.repository.SpringDataInventoryHistoryRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InventoryHistoryRepositoryAdapter implements InventoryHistoryRepository {

    private final SpringDataInventoryHistoryRepository repository;

    public InventoryHistoryRepositoryAdapter(SpringDataInventoryHistoryRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean existsByIdempotencyKeyAndEventType(String idempotencyKey, InventoryHistoryEventType eventType) {
        return repository.existsByIdempotencyKeyAndEventType(idempotencyKey, eventType);
    }

    @Override
    public List<InventoryHistory> saveAll(List<InventoryHistory> histories) {
        return repository.saveAll(histories.stream().map(InventoryPersistenceMapper::toJpa).toList()).stream()
            .map(entity -> new InventoryHistory(
                entity.getHistoryId(),
                entity.getProductId(),
                entity.getEventType(),
                entity.getDelta(),
                entity.getSource(),
                entity.getIdempotencyKey(),
                entity.getCreatedAt()
            ))
            .toList();
    }
}
