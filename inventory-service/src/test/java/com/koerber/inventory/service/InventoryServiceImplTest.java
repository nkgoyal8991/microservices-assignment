package com.koerber.inventory.service;

import com.koerber.inventory.dto.InventoryResponse;
import com.koerber.inventory.dto.InventoryUpdateRequest;
import com.koerber.inventory.dto.InventoryUpdateResponse;
import com.koerber.inventory.exception.ProductNotFoundException;
import com.koerber.inventory.factory.FefoInventoryHandler;
import com.koerber.inventory.factory.InventoryHandlerFactory;
import com.koerber.inventory.model.InventoryBatch;
import com.koerber.inventory.repository.InventoryBatchRepository;
import com.koerber.inventory.service.impl.InventoryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceImplTest {

    @Mock
    private InventoryBatchRepository repository;

    @Mock
    private InventoryHandlerFactory handlerFactory;

    @InjectMocks
    private InventoryServiceImpl inventoryService;

    private FefoInventoryHandler fefoHandler;

    @BeforeEach
    void setUp() {
        fefoHandler = new FefoInventoryHandler();
    }

    @Test
    void getInventoryByProductId_shouldReturnSortedBatches() {
        Long productId = 1002L;
        List<InventoryBatch> batches = List.of(
                InventoryBatch.builder().batchId(9L).productId(productId).productName("Smartphone")
                        .quantity(29).expiryDate(LocalDate.of(2026, 5, 31)).build(),
                InventoryBatch.builder().batchId(10L).productId(productId).productName("Smartphone")
                        .quantity(83).expiryDate(LocalDate.of(2026, 11, 15)).build()
        );

        when(repository.findByProductIdOrderByExpiryDateAsc(productId)).thenReturn(batches);
        when(handlerFactory.getDefaultHandler()).thenReturn(fefoHandler);

        InventoryResponse response = inventoryService.getInventoryByProductId(productId);

        assertEquals(productId, response.getProductId());
        assertEquals("Smartphone", response.getProductName());
        assertEquals(2, response.getBatches().size());
        assertTrue(response.getBatches().get(0).getExpiryDate()
                .isBefore(response.getBatches().get(1).getExpiryDate()));
    }

    @Test
    void getInventoryByProductId_shouldThrowWhenProductNotFound() {
        when(repository.findByProductIdOrderByExpiryDateAsc(9999L)).thenReturn(Collections.emptyList());
        when(handlerFactory.getDefaultHandler()).thenReturn(fefoHandler);

        assertThrows(ProductNotFoundException.class,
                () -> inventoryService.getInventoryByProductId(9999L));
    }

    @Test
    void updateInventory_shouldReserveStockFromEarliestBatches() {
        Long productId = 1002L;
        List<InventoryBatch> batches = new ArrayList<>(List.of(
                InventoryBatch.builder().batchId(9L).productId(productId).productName("Smartphone")
                        .quantity(29).expiryDate(LocalDate.of(2026, 5, 31)).build(),
                InventoryBatch.builder().batchId(10L).productId(productId).productName("Smartphone")
                        .quantity(83).expiryDate(LocalDate.of(2026, 11, 15)).build()
        ));

        when(repository.findByProductIdOrderByExpiryDateAsc(productId)).thenReturn(batches);
        when(handlerFactory.getDefaultHandler()).thenReturn(fefoHandler);
        when(repository.saveAll(anyList())).thenReturn(batches);

        InventoryUpdateRequest request = new InventoryUpdateRequest(productId, 10);
        InventoryUpdateResponse response = inventoryService.updateInventory(request);

        assertEquals(productId, response.getProductId());
        assertEquals(10, response.getQuantityReserved());
        assertTrue(response.getReservedFromBatchIds().contains(9L));
        assertEquals(19, batches.get(0).getQuantity()); // 29 - 10 = 19
    }
}
