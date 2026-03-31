package com.example.inventoryservice.repository;

import com.example.inventoryservice.entity.InventoryReservation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface InventoryReservationRepository extends JpaRepository<InventoryReservation, UUID> {

    @Query("select distinct r from InventoryReservation r left join fetch r.items where r.orderId = :orderId")
    Optional<InventoryReservation> findByOrderIdWithItems(@Param("orderId") String orderId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select distinct r from InventoryReservation r left join fetch r.items where r.orderId = :orderId")
    Optional<InventoryReservation> findByOrderIdForUpdate(@Param("orderId") String orderId);
}
