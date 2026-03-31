package com.example.inventoryservice.service;

import com.example.inventoryservice.dto.PageResult;
import com.example.inventoryservice.dto.request.ConfirmRequest;
import com.example.inventoryservice.dto.request.InventoryConfigUpsertRequest;
import com.example.inventoryservice.dto.request.ReleaseRequest;
import com.example.inventoryservice.dto.request.ReservationItemRequest;
import com.example.inventoryservice.dto.request.ReserveRequest;
import com.example.inventoryservice.dto.request.StockInRequest;
import com.example.inventoryservice.dto.response.InventoryHistoryEntryDto;
import com.example.inventoryservice.dto.response.InventoryMutationResultDto;
import com.example.inventoryservice.dto.response.InventorySnapshotDto;
import com.example.inventoryservice.dto.response.ReservationItemDto;
import com.example.inventoryservice.dto.response.ReservationResultDto;
import com.example.inventoryservice.entity.InventoryHistory;
import com.example.inventoryservice.entity.InventoryItem;
import com.example.inventoryservice.entity.InventoryReservation;
import com.example.inventoryservice.entity.InventoryReservationItem;
import com.example.inventoryservice.exception.InventoryException;
import com.example.inventoryservice.model.InventoryHistorySource;
import com.example.inventoryservice.model.InventoryHistoryType;
import com.example.inventoryservice.model.InventoryStatus;
import com.example.inventoryservice.model.ReservationStatus;
import com.example.inventoryservice.repository.InventoryHistoryRepository;
import com.example.inventoryservice.repository.InventoryItemRepository;
import com.example.inventoryservice.repository.InventoryReservationRepository;
import com.example.inventoryservice.specification.InventoryItemSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class InventoryService {

    private final InventoryItemRepository inventoryItemRepository;
    private final InventoryReservationRepository inventoryReservationRepository;
    private final InventoryHistoryRepository inventoryHistoryRepository;

    public InventoryService(InventoryItemRepository inventoryItemRepository,
                            InventoryReservationRepository inventoryReservationRepository,
                            InventoryHistoryRepository inventoryHistoryRepository) {
        this.inventoryItemRepository = inventoryItemRepository;
        this.inventoryReservationRepository = inventoryReservationRepository;
        this.inventoryHistoryRepository = inventoryHistoryRepository;
    }

    @Transactional(readOnly = true)
    public InventorySnapshotDto getInventoryByProductId(String productId) {
        return toInventorySnapshot(findInventoryOrThrow(productId));
    }

    @Transactional
    public InventorySnapshotDto upsertInventoryConfig(String productId, InventoryConfigUpsertRequest request) {
        validateInventoryConfigRequest(request);

        InventoryItem item = inventoryItemRepository.findById(productId)
            .orElseGet(() -> InventoryItem.newConfig(
                productId,
                request.getLowStockThreshold(),
                request.getWarehouseCode(),
                request.getWarehouseName(),
                request.getIsActive()
            ));

        long availableBefore = safe(item.getAvailableStock());
        long reservedBefore = safe(item.getReservedStock());

        item.setLowStockThreshold(request.getLowStockThreshold());
        item.setWarehouseCode(request.getWarehouseCode());
        item.setWarehouseName(request.getWarehouseName());
        item.setActive(request.getIsActive());

        InventoryItem savedItem = inventoryItemRepository.saveAndFlush(item);
        inventoryHistoryRepository.saveAndFlush(buildHistory(
            savedItem.getProductId(),
            null,
            null,
            InventoryHistoryType.CONFIG_UPDATE,
            0L,
            availableBefore,
            savedItem.getAvailableStock(),
            reservedBefore,
            savedItem.getReservedStock(),
            InventoryHistorySource.ADMIN,
            null,
            "Inventory configuration updated",
            "system",
            null
        ));

        return toInventorySnapshot(savedItem);
    }

    @Transactional(readOnly = true)
    public PageResult<InventorySnapshotDto> listInventory(String productId, InventoryStatus status, Pageable pageable) {
        Page<InventoryItem> page = inventoryItemRepository.findAll(
            InventoryItemSpecifications.withFilters(productId, status),
            pageable
        );
        return toPageResult(page.map(this::toInventorySnapshot));
    }

    @Transactional
    public InventoryMutationResultDto stockIn(StockInRequest request) {
        InventoryItem item = inventoryItemRepository.findByProductIdForUpdate(request.getProductId())
            .orElseThrow(() -> notFound("Inventory item not found for product " + request.getProductId()));

        if (!item.isActive()) {
            throw conflict("Product " + item.getProductId() + " is inactive");
        }

        long availableBefore = safe(item.getAvailableStock());
        long reservedBefore = safe(item.getReservedStock());
        item.setAvailableStock(availableBefore + request.getQuantity());

        InventoryItem savedItem = inventoryItemRepository.saveAndFlush(item);
        InventoryHistory history = inventoryHistoryRepository.saveAndFlush(buildHistory(
            savedItem.getProductId(),
            null,
            null,
            InventoryHistoryType.STOCK_IN,
            request.getQuantity(),
            availableBefore,
            savedItem.getAvailableStock(),
            reservedBefore,
            savedItem.getReservedStock(),
            InventoryHistorySource.ADMIN,
            request.getReferenceCode(),
            request.getNote(),
            request.getPerformedBy(),
            null
        ));

        return InventoryMutationResultDto.builder()
            .historyId(history.getHistoryId())
            .eventType(history.getEventType())
            .inventory(toInventorySnapshot(savedItem))
            .build();
    }

    @Transactional(readOnly = true)
    public PageResult<InventorySnapshotDto> listLowStock(Pageable pageable) {
        Page<InventoryItem> page = inventoryItemRepository.findLowStock(pageable);
        return toPageResult(page.map(this::toInventorySnapshot));
    }

    @Transactional(readOnly = true)
    public PageResult<InventoryHistoryEntryDto> getInventoryHistoryByProductId(String productId,
                                                                               InventoryHistoryType eventType,
                                                                               Pageable pageable) {
        if (!inventoryItemRepository.existsById(productId)) {
            throw notFound("Inventory item not found for product " + productId);
        }

        Page<InventoryHistory> page = eventType == null
            ? inventoryHistoryRepository.findByProductId(productId, pageable)
            : inventoryHistoryRepository.findByProductIdAndEventType(productId, eventType, pageable);

        return toPageResult(page.map(this::toInventoryHistoryEntry));
    }

    @Transactional
    public ReservationResultDto reserve(String idempotencyKey, ReserveRequest request) {
        validateSagaRequest(idempotencyKey, request.getOrderId());
        List<NormalizedReservationItem> normalizedItems = normalizeReservationItems(request.getItems());

        InventoryReservation existingReservation = inventoryReservationRepository.findByOrderIdWithItems(request.getOrderId())
            .orElse(null);
        if (existingReservation != null) {
            if (!sameReservationItems(existingReservation.getItems(), normalizedItems)) {
                throw conflict("Duplicate orderId with different reservation payload: " + request.getOrderId());
            }
            return toReservationResult(existingReservation);
        }

        List<String> productIds = normalizedItems.stream()
            .map(NormalizedReservationItem::productId)
            .sorted()
            .toList();

        Map<String, InventoryItem> inventoryMap = lockAndIndexInventoryItems(productIds);
        List<InventoryHistory> histories = new ArrayList<>();
        InventoryReservation reservation = InventoryReservation.builder()
            .orderId(request.getOrderId())
            .status(ReservationStatus.RESERVED)
            .note(request.getNote())
            .reservedAt(LocalDateTime.now())
            .build();

        for (NormalizedReservationItem normalizedItem : normalizedItems) {
            InventoryItem item = inventoryMap.get(normalizedItem.productId());
            validateReservableItem(item, normalizedItem.quantity());

            long availableBefore = safe(item.getAvailableStock());
            long reservedBefore = safe(item.getReservedStock());

            item.setAvailableStock(availableBefore - normalizedItem.quantity());
            item.setReservedStock(reservedBefore + normalizedItem.quantity());

            reservation.addItem(InventoryReservationItem.builder()
                .productId(normalizedItem.productId())
                .quantity(normalizedItem.quantity())
                .build());
        }

        inventoryItemRepository.saveAll(inventoryMap.values());
        inventoryItemRepository.flush();
        InventoryReservation savedReservation = inventoryReservationRepository.saveAndFlush(reservation);

        for (InventoryReservationItem reservationItem : savedReservation.getItems()) {
            InventoryItem item = inventoryMap.get(reservationItem.getProductId());
            long quantity = reservationItem.getQuantity();
            long availableAfter = safe(item.getAvailableStock());
            long reservedAfter = safe(item.getReservedStock());

            histories.add(buildHistory(
                reservationItem.getProductId(),
                savedReservation.getOrderId(),
                savedReservation.getReservationId(),
                InventoryHistoryType.RESERVE,
                quantity,
                availableAfter + quantity,
                availableAfter,
                reservedAfter - quantity,
                reservedAfter,
                InventoryHistorySource.SAGA,
                null,
                savedReservation.getNote(),
                "camunda",
                idempotencyKey
            ));
        }

        inventoryHistoryRepository.saveAll(histories);
        inventoryHistoryRepository.flush();
        return toReservationResult(savedReservation);
    }

    @Transactional
    public ReservationResultDto confirm(String idempotencyKey, ConfirmRequest request) {
        validateSagaRequest(idempotencyKey, request.getOrderId());

        InventoryReservation reservation = inventoryReservationRepository.findByOrderIdForUpdate(request.getOrderId())
            .orElseThrow(() -> notFound("Reservation not found for order " + request.getOrderId()));

        if (reservation.getStatus() == ReservationStatus.CONFIRMED) {
            return toReservationResult(reservation);
        }
        if (reservation.getStatus() == ReservationStatus.RELEASED) {
            throw conflict("Reservation already released for order " + request.getOrderId());
        }

        Map<String, InventoryItem> inventoryMap = lockAndIndexInventoryItems(extractSortedProductIds(reservation.getItems()));
        List<InventoryHistory> histories = new ArrayList<>();

        for (InventoryReservationItem reservationItem : reservation.getItems()) {
            InventoryItem item = inventoryMap.get(reservationItem.getProductId());
            long quantity = reservationItem.getQuantity();
            long availableBefore = safe(item.getAvailableStock());
            long reservedBefore = safe(item.getReservedStock());

            if (reservedBefore < quantity) {
                throw conflict("Reserved stock is inconsistent for product " + reservationItem.getProductId());
            }

            item.setReservedStock(reservedBefore - quantity);
            histories.add(buildHistory(
                reservationItem.getProductId(),
                reservation.getOrderId(),
                reservation.getReservationId(),
                InventoryHistoryType.CONFIRM,
                quantity,
                availableBefore,
                availableBefore,
                reservedBefore,
                item.getReservedStock(),
                InventoryHistorySource.SAGA,
                null,
                reservation.getNote(),
                "camunda",
                idempotencyKey
            ));
        }

        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setConfirmedAt(LocalDateTime.now());

        inventoryItemRepository.saveAll(inventoryMap.values());
        inventoryItemRepository.flush();
        InventoryReservation savedReservation = inventoryReservationRepository.saveAndFlush(reservation);
        inventoryHistoryRepository.saveAll(histories);
        inventoryHistoryRepository.flush();
        return toReservationResult(savedReservation);
    }

    @Transactional
    public ReservationResultDto release(String idempotencyKey, ReleaseRequest request) {
        validateSagaRequest(idempotencyKey, request.getOrderId());

        InventoryReservation reservation = inventoryReservationRepository.findByOrderIdForUpdate(request.getOrderId())
            .orElseThrow(() -> notFound("Reservation not found for order " + request.getOrderId()));

        if (reservation.getStatus() == ReservationStatus.RELEASED) {
            return toReservationResult(reservation);
        }
        if (reservation.getStatus() == ReservationStatus.CONFIRMED) {
            throw conflict("Reservation already confirmed for order " + request.getOrderId());
        }

        Map<String, InventoryItem> inventoryMap = lockAndIndexInventoryItems(extractSortedProductIds(reservation.getItems()));
        List<InventoryHistory> histories = new ArrayList<>();

        for (InventoryReservationItem reservationItem : reservation.getItems()) {
            InventoryItem item = inventoryMap.get(reservationItem.getProductId());
            long quantity = reservationItem.getQuantity();
            long availableBefore = safe(item.getAvailableStock());
            long reservedBefore = safe(item.getReservedStock());

            if (reservedBefore < quantity) {
                throw conflict("Reserved stock is inconsistent for product " + reservationItem.getProductId());
            }

            item.setReservedStock(reservedBefore - quantity);
            item.setAvailableStock(availableBefore + quantity);

            histories.add(buildHistory(
                reservationItem.getProductId(),
                reservation.getOrderId(),
                reservation.getReservationId(),
                InventoryHistoryType.RELEASE,
                quantity,
                availableBefore,
                item.getAvailableStock(),
                reservedBefore,
                item.getReservedStock(),
                InventoryHistorySource.SAGA,
                null,
                request.getReason(),
                "camunda",
                idempotencyKey
            ));
        }

        reservation.setStatus(ReservationStatus.RELEASED);
        reservation.setReleaseReason(request.getReason());
        reservation.setReleasedAt(LocalDateTime.now());

        inventoryItemRepository.saveAll(inventoryMap.values());
        inventoryItemRepository.flush();
        InventoryReservation savedReservation = inventoryReservationRepository.saveAndFlush(reservation);
        inventoryHistoryRepository.saveAll(histories);
        inventoryHistoryRepository.flush();
        return toReservationResult(savedReservation);
    }

    @Transactional(readOnly = true)
    public ReservationResultDto getReservationByOrderId(String orderId) {
        InventoryReservation reservation = inventoryReservationRepository.findByOrderIdWithItems(orderId)
            .orElseThrow(() -> notFound("Reservation not found for order " + orderId));
        return toReservationResult(reservation);
    }

    private InventoryItem findInventoryOrThrow(String productId) {
        return inventoryItemRepository.findById(productId)
            .orElseThrow(() -> notFound("Inventory item not found for product " + productId));
    }

    private void validateInventoryConfigRequest(InventoryConfigUpsertRequest request) {
        if (request.getLowStockThreshold() == null) {
            throw badRequest("lowStockThreshold is required");
        }
        if (request.getIsActive() == null) {
            throw badRequest("isActive is required");
        }
    }

    private void validateSagaRequest(String idempotencyKey, String orderId) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw badRequest("Idempotency-Key header is required");
        }
        if (!Objects.equals(idempotencyKey, orderId)) {
            throw badRequest("Idempotency-Key must equal orderId");
        }
    }

    private List<NormalizedReservationItem> normalizeReservationItems(List<ReservationItemRequest> requestItems) {
        Map<String, Long> normalized = new LinkedHashMap<>();
        for (ReservationItemRequest item : requestItems) {
            String productId = item.getProductId().trim();
            if (normalized.containsKey(productId)) {
                throw badRequest("Duplicate productId in reserve request: " + productId);
            }
            normalized.put(productId, item.getQuantity());
        }
        return normalized.entrySet()
            .stream()
            .map(entry -> new NormalizedReservationItem(entry.getKey(), entry.getValue()))
            .sorted(Comparator.comparing(NormalizedReservationItem::productId))
            .toList();
    }

    private boolean sameReservationItems(List<InventoryReservationItem> existingItems,
                                         List<NormalizedReservationItem> requestItems) {
        if (existingItems.size() != requestItems.size()) {
            return false;
        }

        Map<String, Long> existingMap = existingItems.stream()
            .collect(Collectors.toMap(InventoryReservationItem::getProductId, InventoryReservationItem::getQuantity));
        Map<String, Long> requestMap = requestItems.stream()
            .collect(Collectors.toMap(NormalizedReservationItem::productId, NormalizedReservationItem::quantity));

        return existingMap.equals(requestMap);
    }

    private Map<String, InventoryItem> lockAndIndexInventoryItems(Collection<String> productIds) {
        List<InventoryItem> items = inventoryItemRepository.findAllByProductIdInForUpdate(productIds);
        Map<String, InventoryItem> itemMap = items.stream()
            .collect(Collectors.toMap(InventoryItem::getProductId, Function.identity()));

        Set<String> missingProductIds = productIds.stream()
            .filter(productId -> !itemMap.containsKey(productId))
            .collect(Collectors.toSet());

        if (!missingProductIds.isEmpty()) {
            throw notFound("Inventory item not found for products " + missingProductIds);
        }
        return itemMap;
    }

    private void validateReservableItem(InventoryItem item, long quantity) {
        if (!item.isActive()) {
            throw conflict("Product " + item.getProductId() + " is inactive");
        }
        if (safe(item.getAvailableStock()) < quantity) {
            throw conflict("Insufficient stock for product " + item.getProductId());
        }
    }

    private List<String> extractSortedProductIds(List<InventoryReservationItem> items) {
        return items.stream()
            .map(InventoryReservationItem::getProductId)
            .sorted()
            .toList();
    }

    private InventoryHistory buildHistory(String productId,
                                          String orderId,
                                          UUID reservationId,
                                          InventoryHistoryType eventType,
                                          long quantity,
                                          long availableBefore,
                                          long availableAfter,
                                          long reservedBefore,
                                          long reservedAfter,
                                          InventoryHistorySource source,
                                          String referenceCode,
                                          String note,
                                          String actor,
                                          String idempotencyKey) {
        return InventoryHistory.builder()
            .productId(productId)
            .orderId(orderId)
            .reservationId(reservationId)
            .eventType(eventType)
            .quantity(quantity)
            .availableBefore(availableBefore)
            .availableAfter(availableAfter)
            .reservedBefore(reservedBefore)
            .reservedAfter(reservedAfter)
            .totalAfter(availableAfter + reservedAfter)
            .source(source)
            .referenceCode(referenceCode)
            .note(note)
            .actor(actor)
            .idempotencyKey(idempotencyKey)
            .build();
    }

    private InventorySnapshotDto toInventorySnapshot(InventoryItem item) {
        return InventorySnapshotDto.builder()
            .productId(item.getProductId())
            .availableStock(item.getAvailableStock())
            .reservedStock(item.getReservedStock())
            .totalStock(item.getTotalStock())
            .lowStockThreshold(item.getLowStockThreshold())
            .warehouseCode(item.getWarehouseCode())
            .warehouseName(item.getWarehouseName())
            .isActive(item.isActive())
            .status(item.getStatus())
            .isLowStock(item.isLowStock())
            .updatedAt(item.getUpdatedAt())
            .build();
    }

    private ReservationResultDto toReservationResult(InventoryReservation reservation) {
        return ReservationResultDto.builder()
            .orderId(reservation.getOrderId())
            .status(reservation.getStatus())
            .items(reservation.getItems().stream()
                .sorted(Comparator.comparing(InventoryReservationItem::getProductId))
                .map(item -> ReservationItemDto.builder()
                    .productId(item.getProductId())
                    .quantity(item.getQuantity())
                    .build())
                .toList())
            .note(reservation.getNote())
            .releaseReason(reservation.getReleaseReason())
            .reservedAt(reservation.getReservedAt())
            .confirmedAt(reservation.getConfirmedAt())
            .releasedAt(reservation.getReleasedAt())
            .updatedAt(reservation.getUpdatedAt())
            .build();
    }

    private InventoryHistoryEntryDto toInventoryHistoryEntry(InventoryHistory history) {
        return InventoryHistoryEntryDto.builder()
            .historyId(history.getHistoryId())
            .productId(history.getProductId())
            .orderId(history.getOrderId())
            .eventType(history.getEventType())
            .quantity(history.getQuantity())
            .availableBefore(history.getAvailableBefore())
            .availableAfter(history.getAvailableAfter())
            .reservedBefore(history.getReservedBefore())
            .reservedAfter(history.getReservedAfter())
            .totalAfter(history.getTotalAfter())
            .source(history.getSource())
            .referenceCode(history.getReferenceCode())
            .note(history.getNote())
            .actor(history.getActor())
            .idempotencyKey(history.getIdempotencyKey())
            .createdAt(history.getCreatedAt())
            .build();
    }

    private <T> PageResult<T> toPageResult(Page<T> page) {
        return PageResult.<T>builder()
            .items(page.getContent())
            .page(page.getNumber())
            .size(page.getSize())
            .totalElements(page.getTotalElements())
            .totalPages(page.getTotalPages())
            .build();
    }

    private long safe(Long value) {
        return value == null ? 0L : value;
    }

    private InventoryException badRequest(String message) {
        return new InventoryException(4000, HttpStatus.BAD_REQUEST, message);
    }

    private InventoryException notFound(String message) {
        return new InventoryException(4040, HttpStatus.NOT_FOUND, message);
    }

    private InventoryException conflict(String message) {
        return new InventoryException(4090, HttpStatus.CONFLICT, message);
    }

    private record NormalizedReservationItem(String productId, long quantity) {
    }
}
