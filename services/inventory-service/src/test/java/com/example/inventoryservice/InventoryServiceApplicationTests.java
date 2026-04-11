package com.example.inventoryservice;

import com.example.inventoryservice.entity.InventoryHistory;
import com.example.inventoryservice.entity.InventoryItem;
import com.example.inventoryservice.entity.InventoryReservation;
import com.example.inventoryservice.model.ReservationStatus;
import com.example.inventoryservice.repository.InventoryHistoryRepository;
import com.example.inventoryservice.repository.InventoryItemRepository;
import com.example.inventoryservice.repository.InventoryReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class InventoryServiceApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InventoryItemRepository inventoryItemRepository;

    @Autowired
    private InventoryReservationRepository inventoryReservationRepository;

    @Autowired
    private InventoryHistoryRepository inventoryHistoryRepository;

    @BeforeEach
    void setUp() {
        inventoryHistoryRepository.deleteAll();
        inventoryReservationRepository.deleteAll();
        inventoryItemRepository.deleteAll();
    }

    @Test
    void stockInAndFetchInventoryShouldReturnDerivedTotals() throws Exception {
        mockMvc.perform(
                put("/api/v1/inventory/P01")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {
                          "lowStockThreshold": 10,
                          "warehouseCode": "MAIN",
                          "warehouseName": "Main Warehouse",
                          "isActive": true
                        }
                        """)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.productId").value("P01"))
            .andExpect(jsonPath("$.result.availableStock").value(0))
            .andExpect(jsonPath("$.result.totalStock").value(0));

        mockMvc.perform(
                post("/api/v1/inventory/stock-in")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {
                          "productId": "P01",
                          "quantity": 100,
                          "referenceCode": "GRN-001",
                          "note": "initial import",
                          "performedBy": "admin"
                        }
                        """)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.eventType").value("STOCK_IN"))
            .andExpect(jsonPath("$.result.inventory.availableStock").value(100))
            .andExpect(jsonPath("$.result.inventory.totalStock").value(100));

        mockMvc.perform(get("/api/v1/inventory/P01"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.productId").value("P01"))
            .andExpect(jsonPath("$.result.availableStock").value(100))
            .andExpect(jsonPath("$.result.reservedStock").value(0))
            .andExpect(jsonPath("$.result.totalStock").value(100))
            .andExpect(jsonPath("$.result.status").value("IN_STOCK"));
    }

    @Test
    void reserveShouldBeIdempotentAndConfirmShouldConsumeReservation() throws Exception {
        inventoryItemRepository.saveAndFlush(InventoryItem.newConfig("P01", 10L, "MAIN", "Main Warehouse", true));
        InventoryItem item = inventoryItemRepository.findById("P01").orElseThrow();
        item.setAvailableStock(100L);
        inventoryItemRepository.saveAndFlush(item);

        String reservePayload = """
            {
              "orderId": "ORDER_123",
              "items": [
                {
                  "productId": "P01",
                  "quantity": 5
                }
              ],
              "note": "checkout"
            }
            """;

        mockMvc.perform(
                post("/api/v1/inventory/reserve")
                    .header("Idempotency-Key", "ORDER_123")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(reservePayload)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.orderId").value("ORDER_123"))
            .andExpect(jsonPath("$.result.status").value("RESERVED"))
            .andExpect(jsonPath("$.result.items[0].productId").value("P01"))
            .andExpect(jsonPath("$.result.items[0].quantity").value(5));

        mockMvc.perform(
                post("/api/v1/inventory/reserve")
                    .header("Idempotency-Key", "ORDER_123")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(reservePayload)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.status").value("RESERVED"));

        mockMvc.perform(get("/api/v1/inventory/P01"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.availableStock").value(95))
            .andExpect(jsonPath("$.result.reservedStock").value(5))
            .andExpect(jsonPath("$.result.totalStock").value(100));

        mockMvc.perform(
                post("/api/v1/inventory/confirm")
                    .header("Idempotency-Key", "ORDER_123")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {
                          "orderId": "ORDER_123"
                        }
                        """)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.status").value("CONFIRMED"));

        mockMvc.perform(get("/api/v1/inventory/P01"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.availableStock").value(95))
            .andExpect(jsonPath("$.result.reservedStock").value(0))
            .andExpect(jsonPath("$.result.totalStock").value(95));

        mockMvc.perform(get("/api/v1/inventory/reserved/ORDER_123"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.status").value("CONFIRMED"));
    }

    @Test
    void releaseShouldRestoreAvailableStockAndExposeHistoryAndLowStock() throws Exception {
        InventoryItem item = inventoryItemRepository.saveAndFlush(
            InventoryItem.newConfig("P02", 25L, "MAIN", "Main Warehouse", true)
        );
        item.setAvailableStock(20L);
        inventoryItemRepository.saveAndFlush(item);

        mockMvc.perform(
                post("/api/v1/inventory/reserve")
                    .header("Idempotency-Key", "ORDER_456")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {
                          "orderId": "ORDER_456",
                          "items": [
                            {
                              "productId": "P02",
                              "quantity": 4
                            }
                          ],
                          "note": "payment pending"
                        }
                        """)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.status").value("RESERVED"));

        mockMvc.perform(
                post("/api/v1/inventory/release")
                    .header("Idempotency-Key", "ORDER_456")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {
                          "orderId": "ORDER_456",
                          "reason": "payment failed"
                        }
                        """)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.status").value("RELEASED"))
            .andExpect(jsonPath("$.result.releaseReason").value("payment failed"));

        mockMvc.perform(
                post("/api/v1/inventory/confirm")
                    .header("Idempotency-Key", "ORDER_456")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {
                          "orderId": "ORDER_456"
                        }
                        """)
            )
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value("Reservation already released for order ORDER_456"));

        mockMvc.perform(get("/api/v1/inventory/P02"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.availableStock").value(20))
            .andExpect(jsonPath("$.result.reservedStock").value(0))
            .andExpect(jsonPath("$.result.totalStock").value(20))
            .andExpect(jsonPath("$.result.status").value("LOW_STOCK"));

        mockMvc.perform(get("/api/v1/inventory/low-stock"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.items[0].productId").value("P02"));

        mockMvc.perform(get("/api/v1/inventory/history/P02"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.totalElements").value(2));

        InventoryReservation reservation = inventoryReservationRepository.findByOrderIdWithItems("ORDER_456").orElseThrow();
        InventoryHistory releaseHistory = inventoryHistoryRepository.findByProductId("P02", org.springframework.data.domain.PageRequest.of(0, 10))
            .getContent()
            .stream()
            .filter(history -> history.getOrderId() != null)
            .findFirst()
            .orElseThrow();

        org.assertj.core.api.Assertions.assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.RELEASED);
        org.assertj.core.api.Assertions.assertThat(releaseHistory.getProductId()).isEqualTo("P02");
    }
}
