package com.koerber.inventory.factory;

import com.koerber.inventory.exception.InsufficientStockException;
import com.koerber.inventory.model.InventoryBatch;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FefoInventoryHandlerTest {

    private FefoInventoryHandler handler;

    @BeforeEach
    void setUp() {
        handler = new FefoInventoryHandler();
    }

    @Test
    void getType_shouldReturnFefo() {
        // When
        String type = handler.getType();

        // Then
        assertEquals("FEFO", type);
    }

    @Test
    void getSortedBatches_shouldSortByExpiryDateAscending() {
        // Given
        List<InventoryBatch> batches = new ArrayList<>();
        batches.add(createBatch(1L, 1001L, "Product A", 50, LocalDate.of(2026, 12, 31)));
        batches.add(createBatch(2L, 1001L, "Product A", 30, LocalDate.of(2026, 3, 15)));
        batches.add(createBatch(3L, 1001L, "Product A", 20, LocalDate.of(2026, 6, 30)));

        // When
        List<InventoryBatch> sorted = handler.getSortedBatches(batches);

        // Then
        assertEquals(3, sorted.size());
        assertEquals(LocalDate.of(2026, 3, 15), sorted.get(0).getExpiryDate());
        assertEquals(LocalDate.of(2026, 6, 30), sorted.get(1).getExpiryDate());
        assertEquals(LocalDate.of(2026, 12, 31), sorted.get(2).getExpiryDate());
    }

    @Test
    void reserveStock_shouldReserveFromOldestBatchFirst() {
        // Given
        List<InventoryBatch> batches = new ArrayList<>();
        batches.add(createBatch(1L, 1001L, "Product A", 50, LocalDate.of(2026, 12, 31)));
        batches.add(createBatch(2L, 1001L, "Product A", 30, LocalDate.of(2026, 3, 15)));
        batches.add(createBatch(3L, 1001L, "Product A", 20, LocalDate.of(2026, 6, 30)));

        List<InventoryBatch> sorted = handler.getSortedBatches(batches);
        int quantityToReserve = 25;

        // When
        List<Long> reservedBatchIds = handler.reserveStock(sorted, quantityToReserve);

        // Then
        assertEquals(1, reservedBatchIds.size());
        assertEquals(2L, reservedBatchIds.get(0)); // Batch 2 expires first
        assertEquals(5, sorted.get(0).getQuantity()); // 30 - 25 = 5 remaining
    }

    @Test
    void reserveStock_shouldReserveFromMultipleBatches() {
        // Given
        List<InventoryBatch> batches = new ArrayList<>();
        batches.add(createBatch(1L, 1001L, "Product A", 50, LocalDate.of(2026, 12, 31)));
        batches.add(createBatch(2L, 1001L, "Product A", 30, LocalDate.of(2026, 3, 15)));
        batches.add(createBatch(3L, 1001L, "Product A", 20, LocalDate.of(2026, 6, 30)));

        List<InventoryBatch> sorted = handler.getSortedBatches(batches);
        int quantityToReserve = 45;

        // When
        List<Long> reservedBatchIds = handler.reserveStock(sorted, quantityToReserve);

        // Then
        assertEquals(2, reservedBatchIds.size());
        assertTrue(reservedBatchIds.contains(2L)); // First batch
        assertTrue(reservedBatchIds.contains(3L)); // Second batch
        assertEquals(0, sorted.get(0).getQuantity()); // First batch depleted
        assertEquals(5, sorted.get(1).getQuantity()); // 20 - 15 = 5 remaining
    }

    @Test
    void reserveStock_shouldThrowExceptionWhenInsufficientStock() {
        // Given
        List<InventoryBatch> batches = new ArrayList<>();
        batches.add(createBatch(1L, 1001L, "Product A", 10, LocalDate.of(2026, 12, 31)));
        batches.add(createBatch(2L, 1001L, "Product A", 15, LocalDate.of(2026, 3, 15)));

        List<InventoryBatch> sorted = handler.getSortedBatches(batches);
        int quantityToReserve = 100;

        // When & Then
        assertThrows(InsufficientStockException.class, () -> {
            handler.reserveStock(sorted, quantityToReserve);
        });
    }

    @Test
    void reserveStock_shouldReserveExactAmount() {
        // Given
        List<InventoryBatch> batches = new ArrayList<>();
        batches.add(createBatch(1L, 1001L, "Product A", 30, LocalDate.of(2026, 3, 15)));

        List<InventoryBatch> sorted = handler.getSortedBatches(batches);
        int quantityToReserve = 30;

        // When
        List<Long> reservedBatchIds = handler.reserveStock(sorted, quantityToReserve);

        // Then
        assertEquals(1, reservedBatchIds.size());
        assertEquals(1L, reservedBatchIds.get(0));
        assertEquals(0, sorted.get(0).getQuantity());
    }

    private InventoryBatch createBatch(Long batchId, Long productId, String productName, 
                                      Integer quantity, LocalDate expiryDate) {
        return InventoryBatch.builder()
                .batchId(batchId)
                .productId(productId)
                .productName(productName)
                .quantity(quantity)
                .expiryDate(expiryDate)
                .build();
    }
}
