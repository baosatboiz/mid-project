package com.example.inventoryservice.service;

import com.example.inventoryservice.dto.request.ConfirmRequest;
import com.example.inventoryservice.dto.request.ReleaseRequest;
import com.example.inventoryservice.dto.request.ReservationItemRequest;
import com.example.inventoryservice.dto.request.ReserveRequest;
import com.example.inventoryservice.dto.response.InventorySnapshotDto;
import com.example.inventoryservice.dto.response.ReservationItemDto;
import com.example.inventoryservice.dto.response.ReservationResultDto;
import com.example.inventoryservice.entity.InventoryItem;
import com.example.inventoryservice.entity.InventoryReservation;
import com.example.inventoryservice.entity.InventoryReservationItem;
import com.example.inventoryservice.exception.AppException;
import com.example.inventoryservice.exception.ErrorCode;
import com.example.inventoryservice.model.InventoryStatus;
import com.example.inventoryservice.model.ReservationStatus;
import com.example.inventoryservice.repository.InventoryItemRepository;
import com.example.inventoryservice.repository.InventoryReservationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class InventoryService {

    private final InventoryItemRepository inventoryItemRepository;
    private final InventoryReservationRepository inventoryReservationRepository;

    public InventoryService(InventoryItemRepository inventoryItemRepository,
                            InventoryReservationRepository inventoryReservationRepository) {
        this.inventoryItemRepository = inventoryItemRepository;
        this.inventoryReservationRepository = inventoryReservationRepository;
    }

    @Transactional(readOnly = true)
    public InventorySnapshotDto getInventoryByProductId(String productId) {
        InventoryItem item = inventoryItemRepository.findById(productId)
            .orElseThrow(() -> new AppException(ErrorCode.INVENTORY_NOT_FOUND, List.of(productId)));

        return mapToSnapshot(item);
    }

    @Transactional
    public ReservationResultDto reserve(String idempotencyKey, ReserveRequest request) {
        log.info("Reserving stock for order: {} with key: {}", request.getOrderId(), idempotencyKey);

        return inventoryReservationRepository.findByOrderIdWithItems(request.getOrderId())
            .map(this::mapToReservationResult)
            .orElseGet(() -> {
                Set<String> productIds = request.getItems().stream()
                    .map(ReservationItemRequest::getProductId)
                    .collect(Collectors.toSet());

                List<InventoryItem> items = inventoryItemRepository.findAllByIdWithLock(productIds);
                Map<String, InventoryItem> itemMap = items.stream()
                    .collect(Collectors.toMap(InventoryItem::getProductId, i -> i));

                validateStockAvailability(request, itemMap);

                InventoryReservation reservation = InventoryReservation.builder()
                    .orderId(request.getOrderId())
                    .status(ReservationStatus.RESERVED)
                    .note(request.getNote())
                    .reservedAt(java.time.LocalDateTime.now())
                    .build();

                List<InventoryReservationItem> resItems = request.getItems().stream()
                    .map(reqItem -> {
                        InventoryItem item = itemMap.get(reqItem.getProductId());
                        item.setAvailableStock(item.getAvailableStock() - reqItem.getQuantity());
                        item.setReservedStock(item.getReservedStock() + reqItem.getQuantity());

                        return InventoryReservationItem.builder()
                            .reservation(reservation)
                            .productId(reqItem.getProductId())
                            .quantity(reqItem.getQuantity())
                            .build();
                    })
                    .collect(Collectors.toList());

                reservation.setItems(resItems);
                inventoryItemRepository.saveAll(items);
                return mapToReservationResult(inventoryReservationRepository.save(reservation));
            });
    }

    @Transactional
    public ReservationResultDto confirm(String idempotencyKey, ConfirmRequest request) {
        log.info("Confirming stock for order: {} with key: {}", request.getOrderId(), idempotencyKey);

        InventoryReservation reservation = inventoryReservationRepository.findByOrderIdWithItems(request.getOrderId())
            .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_NOT_FOUND, request.getOrderId()));

        if (reservation.getStatus() == ReservationStatus.CONFIRMED) {
            return mapToReservationResult(reservation);
        }

        if (reservation.getStatus() != ReservationStatus.RESERVED) {
            throw new AppException(ErrorCode.INVALID_RESERVATION_STATUS,
                "Reservation already " + reservation.getStatus().name().toLowerCase() + " for order " + request.getOrderId());
        }

        Set<String> productIds = reservation.getItems().stream()
            .map(InventoryReservationItem::getProductId)
            .collect(Collectors.toSet());

        List<InventoryItem> items = inventoryItemRepository.findAllByIdWithLock(productIds);
        Map<String, InventoryItem> itemMap = items.stream()
            .collect(Collectors.toMap(InventoryItem::getProductId, i -> i));

        reservation.getItems().forEach(resItem -> {
            InventoryItem item = itemMap.get(resItem.getProductId());
            item.setReservedStock(item.getReservedStock() - resItem.getQuantity());
        });

        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setConfirmedAt(java.time.LocalDateTime.now());
        inventoryItemRepository.saveAll(items);
        return mapToReservationResult(inventoryReservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResultDto release(String idempotencyKey, ReleaseRequest request) {
        log.info("Releasing stock for order: {} with key: {}", request.getOrderId(), idempotencyKey);

        InventoryReservation reservation = inventoryReservationRepository.findByOrderIdWithItems(request.getOrderId())
            .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_NOT_FOUND, request.getOrderId()));

        if (reservation.getStatus() == ReservationStatus.RELEASED) {
            return mapToReservationResult(reservation);
        }

        if (reservation.getStatus() != ReservationStatus.RESERVED) {
            throw new AppException(ErrorCode.INVALID_RESERVATION_STATUS,
                "Reservation already " + reservation.getStatus().name().toLowerCase() + " for order " + request.getOrderId());
        }

        Set<String> productIds = reservation.getItems().stream()
            .map(InventoryReservationItem::getProductId)
            .collect(Collectors.toSet());

        List<InventoryItem> items = inventoryItemRepository.findAllByIdWithLock(productIds);
        Map<String, InventoryItem> itemMap = items.stream()
            .collect(Collectors.toMap(InventoryItem::getProductId, i -> i));

        reservation.getItems().forEach(resItem -> {
            InventoryItem item = itemMap.get(resItem.getProductId());
            item.setAvailableStock(item.getAvailableStock() + resItem.getQuantity());
            item.setReservedStock(item.getReservedStock() - resItem.getQuantity());
        });

        reservation.setStatus(ReservationStatus.RELEASED);
        reservation.setReleasedAt(java.time.LocalDateTime.now());
        reservation.setReleaseReason(request.getReason());
        inventoryItemRepository.saveAll(items);
        return mapToReservationResult(inventoryReservationRepository.save(reservation));
    }

    private void validateStockAvailability(ReserveRequest request, Map<String, InventoryItem> itemMap) {
        List<String> missingProducts = request.getItems().stream()
            .map(ReservationItemRequest::getProductId)
            .filter(id -> !itemMap.containsKey(id))
            .collect(Collectors.toList());

        if (!missingProducts.isEmpty()) {
            throw new AppException(ErrorCode.INVENTORY_NOT_FOUND, missingProducts);
        }

        List<String> insufficientStock = request.getItems().stream()
            .filter(reqItem -> itemMap.get(reqItem.getProductId()).getAvailableStock() < reqItem.getQuantity())
            .map(ReservationItemRequest::getProductId)
            .collect(Collectors.toList());

        if (!insufficientStock.isEmpty()) {
            throw new AppException(ErrorCode.INSUFFICIENT_STOCK, insufficientStock);
        }
    }

    private InventorySnapshotDto mapToSnapshot(InventoryItem item) {
        return InventorySnapshotDto.builder()
            .productId(item.getProductId())
            .availableStock(item.getAvailableStock())
            .reservedStock(item.getReservedStock())
            .totalStock(item.getAvailableStock() + item.getReservedStock())
            .status(calculateStatus(item))
            .build();
    }

    private InventoryStatus calculateStatus(InventoryItem item) {
        if (!item.isActive()) return InventoryStatus.OUT_OF_STOCK;
        return item.getAvailableStock() > 0 ? InventoryStatus.IN_STOCK : InventoryStatus.OUT_OF_STOCK;
    }

    private ReservationResultDto mapToReservationResult(InventoryReservation res) {
        return ReservationResultDto.builder()
            .reservationId(res.getReservationId())
            .orderId(res.getOrderId())
            .status(res.getStatus())
            .releaseReason(res.getReleaseReason())
            .items(res.getItems().stream()
                .map(i -> ReservationItemDto.builder()
                    .productId(i.getProductId())
                    .quantity(i.getQuantity())
                    .build())
                .collect(Collectors.toList()))
            .build();
    }
}
