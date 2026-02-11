package com.koerber.inventory.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.koerber.inventory.dto.InventoryUpdateRequest;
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
class InventoryControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getInventory_shouldReturnBatchesSortedByExpiryDate() throws Exception {
        mockMvc.perform(get("/inventory/1002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(1002))
                .andExpect(jsonPath("$.productName").value("Smartphone"))
                .andExpect(jsonPath("$.batches").isArray())
                .andExpect(jsonPath("$.batches.length()").value(2))
                .andExpect(jsonPath("$.batches[0].batchId").value(9))
                .andExpect(jsonPath("$.batches[1].batchId").value(10));
    }

    @Test
    void getInventory_shouldReturn404ForUnknownProduct() throws Exception {
        mockMvc.perform(get("/inventory/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateInventory_shouldDeductStock() throws Exception {
        InventoryUpdateRequest request = new InventoryUpdateRequest(1001L, 5);

        mockMvc.perform(post("/inventory/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(1001))
                .andExpect(jsonPath("$.quantityReserved").value(5))
                .andExpect(jsonPath("$.reservedFromBatchIds").isArray())
                .andExpect(jsonPath("$.message").value("Inventory updated successfully."));
    }

    @Test
    void updateInventory_shouldReturn400ForInsufficientStock() throws Exception {
        InventoryUpdateRequest request = new InventoryUpdateRequest(1001L, 99999);

        mockMvc.perform(post("/inventory/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
