package com.example.inventoryservice.interfaces.rest;

import com.example.inventoryservice.application.result.InventorySnapshotResult;
import com.example.inventoryservice.application.result.ReservationItemResult;
import com.example.inventoryservice.application.result.ReservationResult;
import com.example.inventoryservice.application.usecase.ConfirmInventoryUseCase;
import com.example.inventoryservice.application.usecase.GetInventorySnapshotUseCase;
import com.example.inventoryservice.application.usecase.ReleaseInventoryUseCase;
import com.example.inventoryservice.application.usecase.ReserveInventoryUseCase;
import com.example.inventoryservice.domain.model.InventoryStatus;
import com.example.inventoryservice.domain.model.ReservationStatus;
import com.example.inventoryservice.interfaces.rest.exception.GlobalExceptionHandler;
import com.example.inventoryservice.interfaces.rest.mapper.InventoryRestMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InventoryController.class)
@Import({InventoryRestMapper.class, GlobalExceptionHandler.class})
class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GetInventorySnapshotUseCase getInventorySnapshotUseCase;

    @MockBean
    private ReserveInventoryUseCase reserveInventoryUseCase;

    @MockBean
    private ConfirmInventoryUseCase confirmInventoryUseCase;

    @MockBean
    private ReleaseInventoryUseCase releaseInventoryUseCase;

    @Test
    void shouldReturnInventorySnapshot() throws Exception {
        when(getInventorySnapshotUseCase.execute("P01")).thenReturn(
            new InventorySnapshotResult("P01", 10L, 2L, 12L, true, InventoryStatus.IN_STOCK, LocalDateTime.now())
        );

        mockMvc.perform(get("/api/v1/inventory/P01"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.productId").value("P01"))
            .andExpect(jsonPath("$.result.availableStock").value(10))
            .andExpect(jsonPath("$.result.status").value("IN_STOCK"));
    }

    @Test
    void shouldReserveInventory() throws Exception {
        when(reserveInventoryUseCase.execute(any())).thenReturn(
            new ReservationResult(
                UUID.randomUUID(),
                "ORDER_1",
                ReservationStatus.RESERVED,
                List.of(new ReservationItemResult("P01", 2L)),
                "checkout",
                null,
                LocalDateTime.now(),
                null,
                null,
                LocalDateTime.now()
            )
        );

        mockMvc.perform(post("/api/v1/inventory/reserve")
                .header("Idempotency-Key", "ORDER_1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "orderId": "ORDER_1",
                      "items": [
                        {
                          "productId": "P01",
                          "quantity": 2
                        }
                      ],
                      "note": "checkout"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.orderId").value("ORDER_1"))
            .andExpect(jsonPath("$.result.status").value("RESERVED"));
    }
}
