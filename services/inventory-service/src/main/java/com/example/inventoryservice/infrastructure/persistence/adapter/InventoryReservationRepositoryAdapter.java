package com.example.inventoryservice.infrastructure.persistence.adapter;

import com.example.inventoryservice.domain.model.InventoryReservation;
import com.example.inventoryservice.domain.repository.InventoryReservationRepository;
import com.example.inventoryservice.infrastructure.persistence.mapper.InventoryPersistenceMapper;
import com.example.inventoryservice.infrastructure.persistence.repository.SpringDataInventoryReservationRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class InventoryReservationRepositoryAdapter implements InventoryReservationRepository {

    private final SpringDataInventoryReservationRepository repository;

    public InventoryReservationRepositoryAdapter(SpringDataInventoryReservationRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<InventoryReservation> findByOrderId(String orderId) {
        return repository.findByOrderId(orderId).map(InventoryPersistenceMapper::toDomain);
    }

    @Override
    public Optional<InventoryReservation> findByOrderIdForUpdate(String orderId) {
        return repository.findByOrderIdForUpdate(orderId).map(InventoryPersistenceMapper::toDomain);
    }

    @Override
    public InventoryReservation save(InventoryReservation reservation) {
        return InventoryPersistenceMapper.toDomain(repository.save(InventoryPersistenceMapper.toJpa(reservation)));
    }
}
