package com.koerber.order.client;

import com.koerber.order.dto.InventoryBatchDto;
import com.koerber.order.dto.InventoryResponse;
import com.koerber.order.dto.InventoryUpdateRequest;
import com.koerber.order.dto.InventoryUpdateResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryClientTest {

    @Mock
    private RestTemplate restTemplate;

    private InventoryClient inventoryClient;

    private final String inventoryServiceUrl = "http://localhost:8081";

    @BeforeEach
    void setUp() {
        inventoryClient = new InventoryClient(restTemplate);
        ReflectionTestUtils.setField(inventoryClient, "inventoryServiceUrl", inventoryServiceUrl);
    }

    @Test
    void getInventory_shouldReturnInventoryResponse() {
        // Given
        Long productId = 1002L;
        InventoryResponse expectedResponse = new InventoryResponse(
                productId,
                "Smartphone",
                List.of(new InventoryBatchDto(9L, 29, LocalDate.of(2026, 5, 31)))
        );

        when(restTemplate.getForObject(
                eq(inventoryServiceUrl + "/inventory/" + productId),
                eq(InventoryResponse.class)
        )).thenReturn(expectedResponse);

        // When
        InventoryResponse actualResponse = inventoryClient.getInventory(productId);

        // Then
        assertNotNull(actualResponse);
        assertEquals(productId, actualResponse.getProductId());
        assertEquals("Smartphone", actualResponse.getProductName());
        assertEquals(1, actualResponse.getBatches().size());
        assertEquals(29, actualResponse.getBatches().get(0).getQuantity());
    }

    @Test
    void updateInventory_shouldReturnUpdateResponse() {
        // Given
        InventoryUpdateRequest request = new InventoryUpdateRequest(1002L, 5);
        InventoryUpdateResponse expectedResponse = new InventoryUpdateResponse(
                1002L,
                "Smartphone",
                5,
                List.of(9L),
                "Inventory updated successfully."
        );

        when(restTemplate.postForObject(
                eq(inventoryServiceUrl + "/inventory/update"),
                eq(request),
                eq(InventoryUpdateResponse.class)
        )).thenReturn(expectedResponse);

        // When
        InventoryUpdateResponse actualResponse = inventoryClient.updateInventory(request);

        // Then
        assertNotNull(actualResponse);
        assertEquals(1002L, actualResponse.getProductId());
        assertEquals("Smartphone", actualResponse.getProductName());
        assertEquals(5, actualResponse.getQuantityReserved());
        assertEquals(1, actualResponse.getReservedFromBatchIds().size());
        assertEquals(9L, actualResponse.getReservedFromBatchIds().get(0));
    }
}
