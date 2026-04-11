package com.example.inventoryservice.controller;

import com.example.inventoryservice.dto.ApiResponse;
import com.example.inventoryservice.dto.PageResult;
import com.example.inventoryservice.dto.request.ConfirmRequest;
import com.example.inventoryservice.dto.request.InventoryConfigUpsertRequest;
import com.example.inventoryservice.dto.request.ReleaseRequest;
import com.example.inventoryservice.dto.request.ReserveRequest;
import com.example.inventoryservice.dto.request.StockInRequest;
import com.example.inventoryservice.dto.response.InventoryHistoryEntryDto;
import com.example.inventoryservice.dto.response.InventoryMutationResultDto;
import com.example.inventoryservice.dto.response.InventorySnapshotDto;
import com.example.inventoryservice.dto.response.ReservationResultDto;
import com.example.inventoryservice.model.InventoryHistoryType;
import com.example.inventoryservice.model.InventoryStatus;
import com.example.inventoryservice.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
        "productId",
        "availableStock",
        "reservedStock",
        "lowStockThreshold",
        "updatedAt",
        "createdAt"
    );

    private static final Set<String> ALLOWED_HISTORY_SORT_FIELDS = Set.of(
        "productId",
        "orderId",
        "eventType",
        "createdAt"
    );

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ApiResponse<InventorySnapshotDto>> getInventoryByProductId(@PathVariable String productId) {
        return ResponseEntity.ok(success(inventoryService.getInventoryByProductId(productId)));
    }

    @PutMapping("/{productId}")
    public ResponseEntity<ApiResponse<InventorySnapshotDto>> upsertInventoryConfig(
        @PathVariable String productId,
        @Valid @RequestBody InventoryConfigUpsertRequest request
    ) {
        return ResponseEntity.ok(success(inventoryService.upsertInventoryConfig(productId, request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<InventorySnapshotDto>>> listInventory(
        @RequestParam(required = false) String productId,
        @RequestParam(required = false) InventoryStatus status,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "updatedAt,desc") String sort
    ) {
        return ResponseEntity.ok(success(
            inventoryService.listInventory(productId, status, buildPageable(page, size, sort, ALLOWED_SORT_FIELDS))
        ));
    }

    @PostMapping("/stock-in")
    public ResponseEntity<ApiResponse<InventoryMutationResultDto>> stockIn(@Valid @RequestBody StockInRequest request) {
        return ResponseEntity.ok(success(inventoryService.stockIn(request)));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<PageResult<InventorySnapshotDto>>> listLowStock(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "updatedAt,desc") String sort
    ) {
        return ResponseEntity.ok(success(
            inventoryService.listLowStock(buildPageable(page, size, sort, ALLOWED_SORT_FIELDS))
        ));
    }

    @GetMapping("/history/{productId}")
    public ResponseEntity<ApiResponse<PageResult<InventoryHistoryEntryDto>>> getInventoryHistoryByProductId(
        @PathVariable String productId,
        @RequestParam(required = false) InventoryHistoryType eventType,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "createdAt,desc") String sort
    ) {
        return ResponseEntity.ok(success(
            inventoryService.getInventoryHistoryByProductId(
                productId,
                eventType,
                buildPageable(page, size, sort, ALLOWED_HISTORY_SORT_FIELDS)
            )
        ));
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

    @GetMapping("/reserved/{orderId}")
    public ResponseEntity<ApiResponse<ReservationResultDto>> getReservationByOrderId(@PathVariable String orderId) {
        return ResponseEntity.ok(success(inventoryService.getReservationByOrderId(orderId)));
    }

    private Pageable buildPageable(int page, int size, String sort, Set<String> allowedSortFields) {
        if (page < 0) {
            throw new IllegalArgumentException("page must be greater than or equal to 0");
        }
        if (size < 1 || size > 200) {
            throw new IllegalArgumentException("size must be between 1 and 200");
        }

        String[] parts = sort.split(",");
        String sortField = parts[0].trim();
        if (!allowedSortFields.contains(sortField)) {
            throw new IllegalArgumentException("Unsupported sort field: " + sortField);
        }

        Sort.Direction direction = parts.length > 1
            ? Sort.Direction.fromOptionalString(parts[1].trim().toUpperCase(Locale.ROOT)).orElse(Sort.Direction.DESC)
            : Sort.Direction.DESC;

        return PageRequest.of(page, size, Sort.by(direction, sortField));
    }

    private <T> ApiResponse<T> success(T result) {
        return ApiResponse.<T>builder()
            .code(1000)
            .message("Operation successful")
            .result(result)
            .build();
    }
}
