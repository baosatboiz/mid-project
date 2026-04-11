package com.example.inventoryservice.interfaces.rest.mapper;

import com.example.inventoryservice.application.command.ConfirmReservationCommand;
import com.example.inventoryservice.application.command.ReleaseReservationCommand;
import com.example.inventoryservice.application.command.ReservationItemCommand;
import com.example.inventoryservice.application.command.ReserveInventoryCommand;
import com.example.inventoryservice.application.result.InventorySnapshotResult;
import com.example.inventoryservice.application.result.ReservationItemResult;
import com.example.inventoryservice.application.result.ReservationResult;
import com.example.inventoryservice.application.command.StockInCommand;
import com.example.inventoryservice.interfaces.rest.dto.request.ConfirmRequest;
import com.example.inventoryservice.interfaces.rest.dto.request.ReleaseRequest;
import com.example.inventoryservice.interfaces.rest.dto.request.ReservationItemRequest;
import com.example.inventoryservice.interfaces.rest.dto.request.ReserveRequest;
import com.example.inventoryservice.interfaces.rest.dto.request.StockInRequest;
import com.example.inventoryservice.interfaces.rest.dto.response.InventorySnapshotResponse;
import com.example.inventoryservice.interfaces.rest.dto.response.ReservationItemResponse;
import com.example.inventoryservice.interfaces.rest.dto.response.ReservationResponse;
import org.springframework.stereotype.Component;

@Component
public class InventoryRestMapper {

    public ReserveInventoryCommand toCommand(String idempotencyKey, ReserveRequest request) {
        return new ReserveInventoryCommand(
            idempotencyKey,
            request.getOrderId(),
            request.getItems().stream().map(this::toCommand).toList(),
            request.getNote()
        );
    }

    public ConfirmReservationCommand toCommand(String idempotencyKey, ConfirmRequest request) {
        return new ConfirmReservationCommand(idempotencyKey, request.getOrderId());
    }

    public ReleaseReservationCommand toCommand(String idempotencyKey, ReleaseRequest request) {
        return new ReleaseReservationCommand(idempotencyKey, request.getOrderId(), request.getReason());
    }

    public StockInCommand toCommand(StockInRequest request) {
        return new StockInCommand(
            request.getProductId(),
            request.getQuantity(),
            request.getReferenceCode(),
            request.getNote(),
            request.getPerformedBy()
        );
    }

    public InventorySnapshotResponse toResponse(InventorySnapshotResult result) {
        InventorySnapshotResponse response = new InventorySnapshotResponse();
        response.setProductId(result.productId());
        response.setAvailableStock(result.availableStock());
        response.setReservedStock(result.reservedStock());
        response.setTotalStock(result.totalStock());
        response.setActive(result.active());
        response.setStatus(result.status());
        response.setUpdatedAt(result.updatedAt());
        return response;
    }

    public ReservationResponse toResponse(ReservationResult result) {
        ReservationResponse response = new ReservationResponse();
        response.setReservationId(result.reservationId());
        response.setOrderId(result.orderId());
        response.setStatus(result.status());
        response.setItems(result.items().stream().map(this::toResponse).toList());
        response.setNote(result.note());
        response.setReleaseReason(result.releaseReason());
        response.setReservedAt(result.reservedAt());
        response.setConfirmedAt(result.confirmedAt());
        response.setReleasedAt(result.releasedAt());
        response.setUpdatedAt(result.updatedAt());
        return response;
    }

    private ReservationItemCommand toCommand(ReservationItemRequest request) {
        return new ReservationItemCommand(request.getProductId(), request.getQuantity());
    }

    private ReservationItemResponse toResponse(ReservationItemResult result) {
        ReservationItemResponse response = new ReservationItemResponse();
        response.setProductId(result.productId());
        response.setQuantity(result.quantity());
        return response;
    }
}
