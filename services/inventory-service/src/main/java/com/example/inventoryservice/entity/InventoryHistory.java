package com.example.inventoryservice.entity;

import com.example.inventoryservice.model.InventoryHistorySource;
import com.example.inventoryservice.model.InventoryHistoryType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "inventory_history")
public class InventoryHistory {

    @Id
    @GeneratedValue
    @Column(name = "history_id", nullable = false, updatable = false)
    private UUID historyId;

    @Column(name = "product_id", nullable = false, length = 64)
    private String productId;

    @Column(name = "order_id", length = 64)
    private String orderId;

    @Column(name = "reservation_id")
    private UUID reservationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 30)
    private InventoryHistoryType eventType;

    @Column(name = "quantity", nullable = false)
    private Long quantity;

    @Column(name = "available_before", nullable = false)
    private Long availableBefore;

    @Column(name = "available_after", nullable = false)
    private Long availableAfter;

    @Column(name = "reserved_before", nullable = false)
    private Long reservedBefore;

    @Column(name = "reserved_after", nullable = false)
    private Long reservedAfter;

    @Column(name = "total_after", nullable = false)
    private Long totalAfter;

    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false, length = 20)
    private InventoryHistorySource source;

    @Column(name = "reference_code", length = 128)
    private String referenceCode;

    @Column(name = "note", length = 2000)
    private String note;

    @Column(name = "actor", length = 128)
    private String actor;

    @Column(name = "idempotency_key", length = 128)
    private String idempotencyKey;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
