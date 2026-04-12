package com.example.inventoryservice.application.usecase;

import com.example.inventoryservice.application.command.StockInCommand;
import com.example.inventoryservice.application.exception.ApplicationError;
import com.example.inventoryservice.application.exception.ApplicationException;
import com.example.inventoryservice.application.mapper.InventoryApplicationMapper;
import com.example.inventoryservice.application.result.InventorySnapshotResult;
import com.example.inventoryservice.domain.model.InventoryHistory;
import com.example.inventoryservice.domain.model.InventoryHistoryEventType;
import com.example.inventoryservice.domain.model.InventoryItem;
import com.example.inventoryservice.domain.repository.InventoryHistoryRepository;
import com.example.inventoryservice.domain.repository.InventoryItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class StockInUseCase {

    private final InventoryItemRepository inventoryItemRepository;
    private final InventoryHistoryRepository inventoryHistoryRepository;

    public StockInUseCase(
        InventoryItemRepository inventoryItemRepository,
        InventoryHistoryRepository inventoryHistoryRepository
    ) {
        this.inventoryItemRepository = inventoryItemRepository;
        this.inventoryHistoryRepository = inventoryHistoryRepository;
    }

    @Transactional
    public InventorySnapshotResult execute(StockInCommand command) {
        InventoryItem item = inventoryItemRepository.findById(command.productId())
            .orElseGet(() -> InventoryItem.create(command.productId()));

        item.stockIn(command.quantity());

        inventoryItemRepository.saveAll(List.of(item));

        String idempotencyKey = (command.referenceCode() != null && !command.referenceCode().isBlank())
            ? command.referenceCode()
            : "stock-in-" + item.getProductId() + "-" + System.currentTimeMillis();

        InventoryHistory history = InventoryHistory.record(
            item.getProductId(),
            InventoryHistoryEventType.StockedIn,
            command.quantity(),
            command.performedBy(),
            idempotencyKey,
            LocalDateTime.now()
        );
        inventoryHistoryRepository.saveAll(List.of(history));

        return InventoryApplicationMapper.toSnapshotResult(item);
    }
}
