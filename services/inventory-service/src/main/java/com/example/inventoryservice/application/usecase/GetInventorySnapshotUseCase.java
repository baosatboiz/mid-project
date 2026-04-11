package com.example.inventoryservice.application.usecase;

import com.example.inventoryservice.application.exception.ApplicationError;
import com.example.inventoryservice.application.exception.ApplicationException;
import com.example.inventoryservice.application.mapper.InventoryApplicationMapper;
import com.example.inventoryservice.application.result.InventorySnapshotResult;
import com.example.inventoryservice.domain.repository.InventoryItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetInventorySnapshotUseCase {

    private final InventoryItemRepository inventoryItemRepository;

    public GetInventorySnapshotUseCase(InventoryItemRepository inventoryItemRepository) {
        this.inventoryItemRepository = inventoryItemRepository;
    }

    @Transactional(readOnly = true)
    public InventorySnapshotResult execute(String productId) {
        return inventoryItemRepository.findById(productId)
            .map(InventoryApplicationMapper::toSnapshotResult)
            .orElseThrow(() -> new ApplicationException(ApplicationError.INVENTORY_NOT_FOUND, productId));
    }
}
