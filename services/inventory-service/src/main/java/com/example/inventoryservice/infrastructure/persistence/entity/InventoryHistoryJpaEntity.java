package com.example.inventoryservice.infrastructure.persistence.entity;

import com.example.inventoryservice.domain.model.InventoryHistoryEventType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "inventory_history",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_inventory_history_idempotency_event_product",
        columnNames = {"idempotency_key", "event_type", "product_id"}
    )
)
public class InventoryHistoryJpaEntity {

    @Id
    @GeneratedValue
    @Column(name = "history_id", nullable = false, updatable = false)
    private UUID historyId;

    @Column(name = "product_id", nullable = false, length = 64)
    private String productId;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 40)
    private InventoryHistoryEventType eventType;

    @Column(name = "delta", nullable = false)
    private Long delta;

    @Column(name = "source", nullable = false, length = 64)
    private String source;

    @Column(name = "idempotency_key", nullable = false, length = 64)
    private String idempotencyKey;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public UUID getHistoryId() {
        return historyId;
    }

    public void setHistoryId(UUID historyId) {
        this.historyId = historyId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public InventoryHistoryEventType getEventType() {
        return eventType;
    }

    public void setEventType(InventoryHistoryEventType eventType) {
        this.eventType = eventType;
    }

    public Long getDelta() {
        return delta;
    }

    public void setDelta(Long delta) {
        this.delta = delta;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
