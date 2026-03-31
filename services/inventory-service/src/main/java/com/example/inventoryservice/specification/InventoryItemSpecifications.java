package com.example.inventoryservice.specification;

import com.example.inventoryservice.entity.InventoryItem;
import com.example.inventoryservice.model.InventoryStatus;
import jakarta.persistence.criteria.Expression;
import org.springframework.data.jpa.domain.Specification;

public final class InventoryItemSpecifications {

    private InventoryItemSpecifications() {
    }

    public static Specification<InventoryItem> withFilters(String productId, InventoryStatus status) {
        return Specification.where(hasProductId(productId)).and(hasStatus(status));
    }

    private static Specification<InventoryItem> hasProductId(String productId) {
        return (root, query, cb) -> {
            if (productId == null || productId.isBlank()) {
                return cb.conjunction();
            }
            return cb.equal(root.get("productId"), productId);
        };
    }

    private static Specification<InventoryItem> hasStatus(InventoryStatus status) {
        return (root, query, cb) -> {
            if (status == null) {
                return cb.conjunction();
            }
            Expression<Long> availableStock = root.get("availableStock").as(Long.class);
            Expression<Long> lowStockThreshold = root.get("lowStockThreshold").as(Long.class);
            return switch (status) {
                case INACTIVE -> cb.isFalse(root.get("active"));
                case OUT_OF_STOCK -> cb.and(
                    cb.isTrue(root.get("active")),
                    cb.equal(availableStock, 0L)
                );
                case LOW_STOCK -> cb.and(
                    cb.isTrue(root.get("active")),
                    cb.greaterThan(availableStock, 0L),
                    cb.lessThanOrEqualTo(availableStock, lowStockThreshold)
                );
                case IN_STOCK -> cb.and(
                    cb.isTrue(root.get("active")),
                    cb.greaterThan(availableStock, lowStockThreshold)
                );
            };
        };
    }
}
