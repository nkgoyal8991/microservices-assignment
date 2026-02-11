package com.koerber.inventory.factory;

import com.koerber.inventory.model.InventoryBatch;

import java.util.List;

/**
 * Strategy interface for handling inventory operations.
 * Implementations define how batches are sorted and how stock is reserved.
 * New strategies can be added by implementing this interface and registering as a Spring bean.
 */
public interface InventoryHandler {

    /**
     * Returns the type identifier for this handler (e.g., "FEFO", "LIFO").
     */
    String getType();

    /**
     * Sorts inventory batches according to the handler's strategy.
     */
    List<InventoryBatch> getSortedBatches(List<InventoryBatch> batches);

    /**
     * Reserves the requested quantity from the sorted batches.
     * Modifies batch quantities in place and returns the IDs of batches used.
     *
     * @throws com.koerber.inventory.exception.InsufficientStockException if stock is insufficient
     */
    List<Long> reserveStock(List<InventoryBatch> sortedBatches, int quantity);
}
