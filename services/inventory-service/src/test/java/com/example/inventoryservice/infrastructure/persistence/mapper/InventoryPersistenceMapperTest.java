package com.example.inventoryservice.infrastructure.persistence.mapper;

import com.example.inventoryservice.domain.model.InventoryHistory;
import com.example.inventoryservice.domain.model.InventoryHistoryEventType;
import com.example.inventoryservice.domain.model.InventoryItem;
import com.example.inventoryservice.infrastructure.persistence.entity.InventoryHistoryJpaEntity;
import com.example.inventoryservice.infrastructure.persistence.entity.InventoryItemJpaEntity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InventoryPersistenceMapperTest {

    @Test
    void shouldMapInventoryItemBothWays() {
        InventoryItemJpaEntity entity = new InventoryItemJpaEntity();
        entity.setProductId("P01");
        entity.setAvailableStock(10L);
        entity.setReservedStock(2L);
        entity.setActive(true);
        entity.setVersion(1L);
        entity.setCreatedAt(LocalDateTime.now().minusHours(1));
        entity.setUpdatedAt(LocalDateTime.now());

        InventoryItem domain = InventoryPersistenceMapper.toDomain(entity);
        InventoryItemJpaEntity mappedBack = InventoryPersistenceMapper.toJpa(domain);

        assertEquals("P01", domain.getProductId());
        assertEquals(10L, mappedBack.getAvailableStock());
        assertEquals(2L, mappedBack.getReservedStock());
    }

    @Test
    void shouldMapHistoryToJpa() {
        InventoryHistory history = new InventoryHistory(
            UUID.randomUUID(),
            "P01",
            InventoryHistoryEventType.InventoryReserved,
            -2L,
            "ReserveInventory",
            "ORDER_1",
            LocalDateTime.now()
        );

        InventoryHistoryJpaEntity entity = InventoryPersistenceMapper.toJpa(history);

        assertEquals("P01", entity.getProductId());
        assertEquals(InventoryHistoryEventType.InventoryReserved, entity.getEventType());
    }
}
