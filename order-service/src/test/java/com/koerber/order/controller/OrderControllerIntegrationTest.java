package com.koerber.order.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.koerber.order.client.InventoryClient;
import com.koerber.order.dto.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private InventoryClient inventoryClient;

    @Test
    void placeOrder_shouldReturn201WithOrderDetails() throws Exception {
        Long productId = 1002L;

        InventoryResponse inventoryResponse = new InventoryResponse(
                productId, "Smartphone",
                List.of(new InventoryBatchDto(9L, 29, LocalDate.of(2026, 5, 31)),
                        new InventoryBatchDto(10L, 83, LocalDate.of(2026, 11, 15)))
        );

        InventoryUpdateResponse updateResponse = new InventoryUpdateResponse(
                productId, "Smartphone", 3, List.of(9L), "Inventory updated successfully."
        );

        when(inventoryClient.getInventory(productId)).thenReturn(inventoryResponse);
        when(inventoryClient.updateInventory(any(InventoryUpdateRequest.class))).thenReturn(updateResponse);

        OrderRequest request = new OrderRequest(productId, 3);

        mockMvc.perform(post("/order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.productId").value(1002))
                .andExpect(jsonPath("$.productName").value("Smartphone"))
                .andExpect(jsonPath("$.quantity").value(3))
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andExpect(jsonPath("$.reservedFromBatchIds[0]").value(9))
                .andExpect(jsonPath("$.message").value("Order placed. Inventory reserved."));
    }

    @Test
    void placeOrder_shouldReturn400WhenInsufficientStock() throws Exception {
        Long productId = 1002L;

        InventoryResponse inventoryResponse = new InventoryResponse(
                productId, "Smartphone",
                List.of(new InventoryBatchDto(9L, 5, LocalDate.of(2026, 5, 31)))
        );

        when(inventoryClient.getInventory(productId)).thenReturn(inventoryResponse);

        OrderRequest request = new OrderRequest(productId, 500);

        mockMvc.perform(post("/order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
