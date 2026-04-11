package com.example.inventoryservice.application.usecase;

import com.example.inventoryservice.application.command.ConfirmReservationCommand;
import com.example.inventoryservice.application.exception.ApplicationError;
import com.example.inventoryservice.application.exception.ApplicationException;
import com.example.inventoryservice.application.mapper.InventoryApplicationMapper;
import com.example.inventoryservice.application.result.ReservationResult;
import com.example.inventoryservice.domain.exception.InvalidReservationStateException;
import com.example.inventoryservice.domain.model.InventoryHistory;
import com.example.inventoryservice.domain.model.InventoryHistoryEventType;
import com.example.inventoryservice.domain.model.InventoryItem;
import com.example.inventoryservice.domain.model.InventoryReservation;
import com.example.inventoryservice.domain.repository.InventoryHistoryRepository;
import com.example.inventoryservice.domain.repository.InventoryItemRepository;
import com.example.inventoryservice.domain.repository.InventoryReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ConfirmInventoryUseCase {

    private final InventoryItemRepository inventoryItemRepository;
    private final InventoryReservationRepository inventoryReservationRepository;
    private final InventoryHistoryRepository inventoryHistoryRepository;

    public ConfirmInventoryUseCase(
        InventoryItemRepository inventoryItemRepository,
        InventoryReservationRepository inventoryReservationRepository,
        InventoryHistoryRepository inventoryHistoryRepository
    ) {
        this.inventoryItemRepository = inventoryItemRepository;
        this.inventoryReservationRepository = inventoryReservationRepository;
        this.inventoryHistoryRepository = inventoryHistoryRepository;
    }

    @Transactional
    public ReservationResult execute(ConfirmReservationCommand command) {
        validateIdempotencyKey(command.idempotencyKey());

        if (inventoryHistoryRepository.existsByIdempotencyKeyAndEventType(
            command.idempotencyKey(),
            InventoryHistoryEventType.InventoryConfirmed
        )) {
            return existingReservation(command.orderId());
        }

        InventoryReservation reservation = inventoryReservationRepository.findByOrderIdForUpdate(command.orderId())
            .orElseThrow(() -> new ApplicationException(ApplicationError.RESERVATION_NOT_FOUND, command.orderId()));

        Set<String> productIds = reservation.getItems().stream()
            .map(item -> item.productId())
            .collect(Collectors.toSet());

        Map<String, InventoryItem> itemMap = inventoryItemRepository.findAllByProductIdsForUpdate(productIds).stream()
            .collect(Collectors.toMap(InventoryItem::getProductId, Function.identity()));

        try {
            reservation.confirm(LocalDateTime.now());
        } catch (InvalidReservationStateException ex) {
            throw new ApplicationException(ApplicationError.INVALID_RESERVATION_STATUS, reservation.getStatus().name());
        }

        reservation.getItems().forEach(item -> itemMap.get(item.productId()).confirm(item.quantity()));
        inventoryItemRepository.saveAll(itemMap.values().stream().toList());
        InventoryReservation savedReservation = inventoryReservationRepository.save(reservation);

        LocalDateTime now = LocalDateTime.now();
        inventoryHistoryRepository.saveAll(reservation.getItems().stream()
            .map(item -> InventoryHistory.record(
                item.productId(),
                InventoryHistoryEventType.InventoryConfirmed,
                -item.quantity(),
                "ConfirmInventory",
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
