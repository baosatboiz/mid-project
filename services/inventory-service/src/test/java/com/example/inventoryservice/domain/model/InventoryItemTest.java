package com.example.inventoryservice.domain.model;

import com.example.inventoryservice.domain.exception.InsufficientStockException;
import com.example.inventoryservice.domain.exception.InvalidReservationStateException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InventoryItemTest {

    @Test
    void reserveShouldMoveStockFromAvailableToReserved() {
        InventoryItem item = InventoryItem.reconstitute("P01", 10, 0, true, 0L, null, null);

        item.reserve(4);

        assertEquals(6, item.getAvailableStock());
        assertEquals(4, item.getReservedStock());
        assertEquals(10, item.totalStock());
    }

    @Test
    void reserveShouldFailWhenStockIsInsufficient() {
        InventoryItem item = InventoryItem.reconstitute("P01", 2, 0, true, 0L, null, null);

        assertThrows(InsufficientStockException.class, () -> item.reserve(3));
    }

    @Test
    void confirmShouldConsumeReservedStock() {
        InventoryItem item = InventoryItem.reconstitute("P01", 8, 2, true, 0L, null, null);

        item.confirm(2);

        assertEquals(8, item.getAvailableStock());
        assertEquals(0, item.getReservedStock());
    }

    @Test
    void releaseShouldRestoreAvailableStock() {
        InventoryItem item = InventoryItem.reconstitute("P01", 8, 2, true, 0L, null, null);

        item.release(2);

        assertEquals(10, item.getAvailableStock());
        assertEquals(0, item.getReservedStock());
    }

    @Test
    void reservationShouldRejectInvalidTransition() {
        InventoryReservation reservation = InventoryReservation.reconstitute(
            null,
            "ORDER_1",
            ReservationStatus.CONFIRMED,
            null,
            null,
            LocalDateTime.now(),
            LocalDateTime.now(),
            null,
            null,
            null,
            List.of(InventoryReservationItem.create("P01", 1))
        );

        assertThrows(InvalidReservationStateException.class, () -> reservation.release(LocalDateTime.now(), "reason"));
    }
}
