package com.example.inventoryservice.application.usecase;

import com.example.inventoryservice.application.command.ReservationItemCommand;
import com.example.inventoryservice.application.command.ReserveInventoryCommand;
import com.example.inventoryservice.application.exception.ApplicationError;
import com.example.inventoryservice.application.exception.ApplicationException;
import com.example.inventoryservice.application.mapper.InventoryApplicationMapper;
import com.example.inventoryservice.application.result.ReservationResult;
import com.example.inventoryservice.domain.exception.InsufficientStockException;
import com.example.inventoryservice.domain.model.InventoryHistory;
import com.example.inventoryservice.domain.model.InventoryHistoryEventType;
import com.example.inventoryservice.domain.model.InventoryItem;
import com.example.inventoryservice.domain.model.InventoryReservation;
import com.example.inventoryservice.domain.model.InventoryReservationItem;
import com.example.inventoryservice.domain.repository.InventoryHistoryRepository;
import com.example.inventoryservice.domain.repository.InventoryItemRepository;
import com.example.inventoryservice.domain.repository.InventoryReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ReserveInventoryUseCase {

    private final InventoryItemRepository inventoryItemRepository;
    private final InventoryReservationRepository inventoryReservationRepository;
    private final InventoryHistoryRepository inventoryHistoryRepository;

    public ReserveInventoryUseCase(
        InventoryItemRepository inventoryItemRepository,
        InventoryReservationRepository inventoryReservationRepository,
        InventoryHistoryRepository inventoryHistoryRepository
    ) {
        this.inventoryItemRepository = inventoryItemRepository;
        this.inventoryReservationRepository = inventoryReservationRepository;
        this.inventoryHistoryRepository = inventoryHistoryRepository;
    }

    @Transactional
    public ReservationResult execute(ReserveInventoryCommand command) {
        validateIdempotencyKey(command.idempotencyKey());

        if (inventoryHistoryRepository.existsByIdempotencyKeyAndEventType(
            command.idempotencyKey(),
            InventoryHistoryEventType.InventoryReserved
        )) {
            return existingReservation(command.orderId());
        }

        return inventoryReservationRepository.findByOrderId(command.orderId())
            .map(InventoryApplicationMapper::toReservationResult)
            .orElseGet(() -> createReservation(command));
    }

    private ReservationResult createReservation(ReserveInventoryCommand command) {
        Set<String> productIds = command.items().stream()
            .map(ReservationItemCommand::productId)
            .collect(Collectors.toSet());

        List<InventoryItem> inventoryItems = inventoryItemRepository.findAllByProductIdsForUpdate(productIds);
        Map<String, InventoryItem> itemMap = inventoryItems.stream()
            .collect(Collectors.toMap(InventoryItem::getProductId, Function.identity()));

        List<String> missingProducts = productIds.stream()
            .filter(productId -> !itemMap.containsKey(productId))
            .toList();
        if (!missingProducts.isEmpty()) {
            throw new ApplicationException(ApplicationError.INVENTORY_NOT_FOUND, missingProducts);
        }

        try {
            command.items().forEach(item -> itemMap.get(item.productId()).reserve(item.quantity()));
        } catch (InsufficientStockException ex) {
            List<String> insufficientProducts = command.items().stream()
                .filter(item -> itemMap.get(item.productId()).getAvailableStock() < item.quantity())
                .map(ReservationItemCommand::productId)
                .toList();
            throw new ApplicationException(ApplicationError.INSUFFICIENT_STOCK, insufficientProducts);
        }

        LocalDateTime now = LocalDateTime.now();
        InventoryReservation reservation = InventoryReservation.create(
            command.orderId(),
            command.note(),
            now,
            command.items().stream()
                .map(item -> InventoryReservationItem.create(item.productId(), item.quantity()))
                .toList()
        );

        inventoryItemRepository.saveAll(inventoryItems);
        InventoryReservation savedReservation = inventoryReservationRepository.save(reservation);
        inventoryHistoryRepository.saveAll(command.items().stream()
            .map(item -> InventoryHistory.record(
                item.productId(),
                InventoryHistoryEventType.InventoryReserved,
                -item.quantity(),
                "ReserveInventory",
                command.idempotencyKey(),
                now
            ))
            .toList());
        return InventoryApplicationMapper.toReservationResult(savedReservation);
    }

    private ReservationResult existingReservation(String orderId) {
        return inventoryReservationRepository.findByOrderId(orderId)
            .map(InventoryApplicationMapper::toReservationResult)
            .orElseThrow(() -> new ApplicationException(ApplicationError.RESERVATION_NOT_FOUND, orderId));
    }

    private void validateIdempotencyKey(String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new ApplicationException(ApplicationError.IDEMPOTENCY_KEY_REQUIRED);
        }
    }
}
