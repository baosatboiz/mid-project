package com.example.inventoryservice.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "inventory_reservation_item",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_inventory_reservation_item_reservation_product",
        columnNames = {"reservation_id", "product_id"}
    )
)
public class InventoryReservationItemJpaEntity {

    @Id
    @GeneratedValue
    @Column(name = "reservation_item_id", nullable = false, updatable = false)
    private UUID reservationItemId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false)
    private InventoryReservationJpaEntity reservation;

    @Column(name = "product_id", nullable = false, length = 64)
    private String productId;

    @Column(name = "quantity", nullable = false)
    private Long quantity;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public UUID getReservationItemId() {
        return reservationItemId;
    }

    public void setReservationItemId(UUID reservationItemId) {
        this.reservationItemId = reservationItemId;
    }

    public InventoryReservationJpaEntity getReservation() {
        return reservation;
    }

    public void setReservation(InventoryReservationJpaEntity reservation) {
        this.reservation = reservation;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public Long getQuantity() {
        return quantity;
    }

    public void setQuantity(Long quantity) {
        this.quantity = quantity;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
