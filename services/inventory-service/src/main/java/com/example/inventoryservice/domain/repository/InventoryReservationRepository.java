package com.example.inventoryservice.domain.repository;

import com.example.inventoryservice.domain.model.InventoryReservation;

import java.util.Optional;

public interface InventoryReservationRepository {

    Optional<InventoryReservation> findByOrderId(String orderId);

    Optional<InventoryReservation> findByOrderIdForUpdate(String orderId);

    InventoryReservation save(InventoryReservation reservation);
}
