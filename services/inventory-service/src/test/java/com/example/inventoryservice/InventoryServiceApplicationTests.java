package com.example.inventoryservice;

import com.example.inventoryservice.infrastructure.persistence.entity.InventoryItemJpaEntity;
import com.example.inventoryservice.infrastructure.persistence.repository.SpringDataInventoryHistoryRepository;
import com.example.inventoryservice.infrastructure.persistence.repository.SpringDataInventoryItemRepository;
import com.example.inventoryservice.infrastructure.persistence.repository.SpringDataInventoryReservationRepository;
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
    private SpringDataInventoryItemRepository inventoryItemRepository;

    @Autowired
    private SpringDataInventoryReservationRepository inventoryReservationRepository;

    @Autowired
    private SpringDataInventoryHistoryRepository inventoryHistoryRepository;

    @BeforeEach
    void setUp() {
        inventoryHistoryRepository.deleteAll();
        inventoryReservationRepository.deleteAll();
        inventoryItemRepository.deleteAll();
    }

    @Test
    void getInventorySnapshotShouldWork() throws Exception {
        inventoryItemRepository.save(seedItem("P01", 100L));

        mockMvc.perform(get("/api/v1/inventory/P01"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.availableStock").value(100))
            .andExpect(jsonPath("$.result.status").value("IN_STOCK"));
    }

    @Test
    void reserveAndConfirmShouldWork() throws Exception {
        inventoryItemRepository.save(seedItem("P01", 100L));

        mockMvc.perform(post("/api/v1/inventory/reserve")
                .header("Idempotency-Key", "ORDER_123")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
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
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.status").value("RESERVED"));

        mockMvc.perform(post("/api/v1/inventory/confirm")
                .header("Idempotency-Key", "ORDER_123")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "orderId": "ORDER_123"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.status").value("CONFIRMED"));

        mockMvc.perform(get("/api/v1/inventory/P01"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.availableStock").value(95))
            .andExpect(jsonPath("$.result.reservedStock").value(0))
            .andExpect(jsonPath("$.result.totalStock").value(95));
    }

    @Test
    void releaseShouldRestoreStock() throws Exception {
        inventoryItemRepository.save(seedItem("P02", 20L));

        mockMvc.perform(post("/api/v1/inventory/reserve")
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
                    """))
            .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/inventory/release")
                .header("Idempotency-Key", "ORDER_456")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "orderId": "ORDER_456",
                      "reason": "payment failed"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.status").value("RELEASED"));

        mockMvc.perform(get("/api/v1/inventory/P02"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.availableStock").value(20))
            .andExpect(jsonPath("$.result.reservedStock").value(0))
            .andExpect(jsonPath("$.result.totalStock").value(20));
    }

    @Test
    void reserveShouldReturnConflictWhenStockIsInsufficient() throws Exception {
        inventoryItemRepository.save(seedItem("P03", 1L));

        mockMvc.perform(post("/api/v1/inventory/reserve")
                .header("Idempotency-Key", "ORDER_789")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "orderId": "ORDER_789",
                      "items": [
                        {
                          "productId": "P03",
                          "quantity": 2
                        }
                      ]
                    }
                    """))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value(4001));
    }

    private InventoryItemJpaEntity seedItem(String productId, long availableStock) {
        InventoryItemJpaEntity entity = new InventoryItemJpaEntity();
        entity.setProductId(productId);
        entity.setAvailableStock(availableStock);
        entity.setReservedStock(0L);
        entity.setActive(true);
        return entity;
    }
}
