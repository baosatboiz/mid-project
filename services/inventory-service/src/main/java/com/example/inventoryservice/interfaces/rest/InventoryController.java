package com.example.inventoryservice.interfaces.rest;

import com.example.inventoryservice.application.usecase.ConfirmInventoryUseCase;
import com.example.inventoryservice.application.usecase.GetInventorySnapshotUseCase;
import com.example.inventoryservice.application.usecase.ReleaseInventoryUseCase;
import com.example.inventoryservice.application.usecase.ReserveInventoryUseCase;
import com.example.inventoryservice.application.usecase.StockInUseCase;
import com.example.inventoryservice.interfaces.rest.dto.ApiResponse;
import com.example.inventoryservice.interfaces.rest.dto.request.ConfirmRequest;
import com.example.inventoryservice.interfaces.rest.dto.request.ReleaseRequest;
import com.example.inventoryservice.interfaces.rest.dto.request.ReserveRequest;
import com.example.inventoryservice.interfaces.rest.dto.request.StockInRequest;
import com.example.inventoryservice.interfaces.rest.dto.response.InventorySnapshotResponse;
import com.example.inventoryservice.interfaces.rest.dto.response.ReservationResponse;
import com.example.inventoryservice.interfaces.rest.mapper.InventoryRestMapper;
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

    private final GetInventorySnapshotUseCase getInventorySnapshotUseCase;
    private final ReserveInventoryUseCase reserveInventoryUseCase;
    private final ConfirmInventoryUseCase confirmInventoryUseCase;
    private final ReleaseInventoryUseCase releaseInventoryUseCase;
    private final StockInUseCase stockInUseCase;
    private final InventoryRestMapper mapper;

    public InventoryController(
        GetInventorySnapshotUseCase getInventorySnapshotUseCase,
        ReserveInventoryUseCase reserveInventoryUseCase,
        ConfirmInventoryUseCase confirmInventoryUseCase,
        ReleaseInventoryUseCase releaseInventoryUseCase,
        StockInUseCase stockInUseCase,
        InventoryRestMapper mapper
    ) {
        this.getInventorySnapshotUseCase = getInventorySnapshotUseCase;
        this.reserveInventoryUseCase = reserveInventoryUseCase;
        this.confirmInventoryUseCase = confirmInventoryUseCase;
        this.releaseInventoryUseCase = releaseInventoryUseCase;
        this.stockInUseCase = stockInUseCase;
        this.mapper = mapper;
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ApiResponse<InventorySnapshotResponse>> getInventory(@PathVariable String productId) {
        return ResponseEntity.ok(ApiResponse.success(
            mapper.toResponse(getInventorySnapshotUseCase.execute(productId))
        ));
    }

    @PostMapping("/reserve")
    public ResponseEntity<ApiResponse<ReservationResponse>> reserve(
        @RequestHeader("Idempotency-Key") String idempotencyKey,
        @Valid @RequestBody ReserveRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
            mapper.toResponse(reserveInventoryUseCase.execute(mapper.toCommand(idempotencyKey, request)))
        ));
    }

    @PostMapping("/confirm")
    public ResponseEntity<ApiResponse<ReservationResponse>> confirm(
        @RequestHeader("Idempotency-Key") String idempotencyKey,
        @Valid @RequestBody ConfirmRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
            mapper.toResponse(confirmInventoryUseCase.execute(mapper.toCommand(idempotencyKey, request)))
        ));
    }

    @PostMapping("/release")
    public ResponseEntity<ApiResponse<ReservationResponse>> release(
        @RequestHeader("Idempotency-Key") String idempotencyKey,
        @Valid @RequestBody ReleaseRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
            mapper.toResponse(releaseInventoryUseCase.execute(mapper.toCommand(idempotencyKey, request)))
        ));
    }

    @PostMapping("/stock-in")
    public ResponseEntity<ApiResponse<InventorySnapshotResponse>> stockIn(@Valid @RequestBody StockInRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
            mapper.toResponse(stockInUseCase.execute(mapper.toCommand(request)))
        ));
    }
}
