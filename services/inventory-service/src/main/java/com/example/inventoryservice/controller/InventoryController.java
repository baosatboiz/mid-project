package com.example.inventoryservice.controller;

import com.example.inventoryservice.dto.ApiResponse;
import com.example.inventoryservice.dto.request.ConfirmRequest;
import com.example.inventoryservice.dto.request.ReleaseRequest;
import com.example.inventoryservice.dto.request.ReserveRequest;
import com.example.inventoryservice.dto.response.InventorySnapshotDto;
import com.example.inventoryservice.dto.response.ReservationResultDto;
import com.example.inventoryservice.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ApiResponse<InventorySnapshotDto>> getInventoryByProductId(@PathVariable String productId) {
        return ResponseEntity.ok(success(inventoryService.getInventoryByProductId(productId)));
    }

    @PostMapping("/reserve")
    public ResponseEntity<ApiResponse<ReservationResultDto>> reserve(
        @RequestHeader("Idempotency-Key") String idempotencyKey,
        @Valid @RequestBody ReserveRequest request
    ) {
        return ResponseEntity.ok(success(inventoryService.reserve(idempotencyKey, request)));
    }

    @PostMapping("/confirm")
    public ResponseEntity<ApiResponse<ReservationResultDto>> confirm(
        @RequestHeader("Idempotency-Key") String idempotencyKey,
        @Valid @RequestBody ConfirmRequest request
    ) {
        return ResponseEntity.ok(success(inventoryService.confirm(idempotencyKey, request)));
    }

    @PostMapping("/release")
    public ResponseEntity<ApiResponse<ReservationResultDto>> release(
        @RequestHeader("Idempotency-Key") String idempotencyKey,
        @Valid @RequestBody ReleaseRequest request
    ) {
        return ResponseEntity.ok(success(inventoryService.release(idempotencyKey, request)));
    }

    private <T> ApiResponse<T> success(T result) {
        return ApiResponse.<T>builder()
            .code(1000)
            .message("Operation successful")
            .result(result)
            .build();
    }
}
