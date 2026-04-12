package com.example.inventoryservice.application.usecase;

import com.example.inventoryservice.application.command.ReservationItemCommand;
import com.example.inventoryservice.application.command.ReserveInventoryCommand;
import com.example.inventoryservice.application.exception.ApplicationError;
import com.example.inventoryservice.application.exception.ApplicationException;
import com.example.inventoryservice.domain.model.InventoryItem;
import com.example.inventoryservice.domain.model.InventoryReservation;
import com.example.inventoryservice.domain.repository.InventoryHistoryRepository;
import com.example.inventoryservice.domain.repository.InventoryItemRepository;
import com.example.inventoryservice.domain.repository.InventoryReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReserveInventoryUseCaseTest {

    private InventoryItemRepository inventoryItemRepository;
    private InventoryReservationRepository inventoryReservationRepository;
    private InventoryHistoryRepository inventoryHistoryRepository;
    private ReserveInventoryUseCase useCase;

    @BeforeEach
    void setUp() {
        inventoryItemRepository = Mockito.mock(InventoryItemRepository.class);
        inventoryReservationRepository = Mockito.mock(InventoryReservationRepository.class);
        inventoryHistoryRepository = Mockito.mock(InventoryHistoryRepository.class);
        useCase = new ReserveInventoryUseCase(
            inventoryItemRepository,
            inventoryReservationRepository,
            inventoryHistoryRepository
        );
    }

    @Test
    void shouldCreateReservationWhenStockIsAvailable() {
        ReserveInventoryCommand command = new ReserveInventoryCommand(
            "ORDER_1",
            "ORDER_1",
            List.of(new ReservationItemCommand("P01", 2L)),
            "checkout"
        );
        InventoryItem item = InventoryItem.reconstitute("P01", 10, 0, true, 0L, null, null);

        when(inventoryHistoryRepository.existsByIdempotencyKeyAndEventType(any(), any())).thenReturn(false);
        when(inventoryReservationRepository.findByOrderId("ORDER_1")).thenReturn(Optional.empty());
        when(inventoryItemRepository.findAllByProductIdsForUpdate(any())).thenReturn(List.of(item));
        when(inventoryReservationRepository.save(any())).thenAnswer(invocation -> {
            InventoryReservation reservation = invocation.getArgument(0);
            return InventoryReservation.reconstitute(
                java.util.UUID.randomUUID(),
                reservation.getOrderId(),
                reservation.getStatus(),
                reservation.getNote(),
                reservation.getReleaseReason(),
                reservation.getReservedAt(),
                reservation.getConfirmedAt(),
                reservation.getReleasedAt(),
                reservation.getCreatedAt(),
                reservation.getUpdatedAt(),
                reservation.getItems()
            );
        });

        var result = useCase.execute(command);

        assertEquals("ORDER_1", result.orderId());
        assertEquals(1, result.items().size());
        assertEquals("RESERVED", result.status().name());
        verify(inventoryHistoryRepository).saveAll(any());
    }

    @Test
    void shouldRejectBlankIdempotencyKey() {
        ReserveInventoryCommand command = new ReserveInventoryCommand(
            " ",
            "ORDER_1",
            List.of(new ReservationItemCommand("P01", 2L)),
            null
        );

        ApplicationException exception = assertThrows(ApplicationException.class, () -> useCase.execute(command));

        assertEquals(ApplicationError.IDEMPOTENCY_KEY_REQUIRED, exception.getError());
        verify(inventoryReservationRepository, never()).findByOrderId(any());
    }

    @Test
    void shouldRejectMissingInventoryItem() {
        ReserveInventoryCommand command = new ReserveInventoryCommand(
            "ORDER_1",
            "ORDER_1",
            List.of(new ReservationItemCommand("P01", 2L)),
            null
        );

        when(inventoryHistoryRepository.existsByIdempotencyKeyAndEventType(any(), any())).thenReturn(false);
        when(inventoryReservationRepository.findByOrderId("ORDER_1")).thenReturn(Optional.empty());
        when(inventoryItemRepository.findAllByProductIdsForUpdate(any())).thenReturn(List.of());

        ApplicationException exception = assertThrows(ApplicationException.class, () -> useCase.execute(command));

        assertEquals(ApplicationError.INVENTORY_NOT_FOUND, exception.getError());
    }

    @Test
    void shouldReturnExistingReservationForRepeatedReserve() {
        InventoryReservation existing = InventoryReservation.reconstitute(
            java.util.UUID.randomUUID(),
            "ORDER_1",
            com.example.inventoryservice.domain.model.ReservationStatus.RESERVED,
            "checkout",
            null,
            LocalDateTime.now(),
            null,
            null,
            null,
            null,
            List.of(com.example.inventoryservice.domain.model.InventoryReservationItem.create("P01", 2))
        );

        when(inventoryHistoryRepository.existsByIdempotencyKeyAndEventType(eq("ORDER_1"), any())).thenReturn(true);
        when(inventoryReservationRepository.findByOrderId("ORDER_1")).thenReturn(Optional.of(existing));

        var result = useCase.execute(new ReserveInventoryCommand(
            "ORDER_1",
            "ORDER_1",
            List.of(new ReservationItemCommand("P01", 2L)),
            "checkout"
        ));

        assertEquals("RESERVED", result.status().name());
        verify(inventoryItemRepository, never()).findAllByProductIdsForUpdate(any());
    }
}
