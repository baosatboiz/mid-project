package com.example.inventoryservice;

import com.example.inventoryservice.entity.InventoryItem;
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

    @BeforeEach
    void setUp() {
        inventoryReservationRepository.deleteAll();
        inventoryItemRepository.deleteAll();
    }

    @Test
    void getInventorySnapshotShouldWork() throws Exception {
        // Seed data via Repository directly
        inventoryItemRepository.save(InventoryItem.builder()
            .productId("P01")
            .availableStock(100L)
            .reservedStock(0L)
            .active(true)
            .build());

        mockMvc.perform(get("/api/v1/inventory/P01"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.availableStock").value(100))
            .andExpect(jsonPath("$.result.status").value("IN_STOCK"));
    }

    @Test
    void reserveAndConfirmShouldWork() throws Exception {
        // Seed data
        inventoryItemRepository.save(InventoryItem.builder()
            .productId("P01")
            .availableStock(100L)
            .reservedStock(0L)
            .active(true)
            .build());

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

        // Reserve
        mockMvc.perform(
                post("/api/v1/inventory/reserve")
                    .header("Idempotency-Key", "ORDER_123")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(reservePayload)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.status").value("RESERVED"));

        // Confirm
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

        // Final Stock Check
        mockMvc.perform(get("/api/v1/inventory/P01"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.availableStock").value(95))
            .andExpect(jsonPath("$.result.reservedStock").value(0))
            .andExpect(jsonPath("$.result.totalStock").value(95));
    }

    @Test
    void releaseShouldRestoreStock() throws Exception {
        inventoryItemRepository.save(InventoryItem.builder()
            .productId("P02")
            .availableStock(20L)
            .reservedStock(0L)
            .active(true)
            .build());

        // Reserve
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
                          ]
                        }
                        """)
            )
            .andExpect(status().isOk());

        // Release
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
            .andExpect(jsonPath("$.result.status").value("RELEASED"));

        // Check Restoration
        mockMvc.perform(get("/api/v1/inventory/P02"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.availableStock").value(20))
            .andExpect(jsonPath("$.result.totalStock").value(20));
    }
}
