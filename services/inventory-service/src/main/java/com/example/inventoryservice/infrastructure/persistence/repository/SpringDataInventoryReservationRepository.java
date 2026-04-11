package com.example.inventoryservice.infrastructure.persistence.repository;

import com.example.inventoryservice.infrastructure.persistence.entity.InventoryReservationJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataInventoryReservationRepository extends JpaRepository<InventoryReservationJpaEntity, UUID> {

    @EntityGraph(attributePaths = "items")
    @Query("select distinct r from InventoryReservationJpaEntity r left join fetch r.items where r.orderId = :orderId")
    Optional<InventoryReservationJpaEntity> findByOrderId(@Param("orderId") String orderId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = "items")
    @Query("select distinct r from InventoryReservationJpaEntity r left join fetch r.items where r.orderId = :orderId")
    Optional<InventoryReservationJpaEntity> findByOrderIdForUpdate(@Param("orderId") String orderId);
}
