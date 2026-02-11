package com.koerber.inventory.factory;

import com.koerber.inventory.exception.InsufficientStockException;
import com.koerber.inventory.model.InventoryBatch;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * First Expiry First Out (FEFO) inventory handler.
 * Sorts batches by expiry date ascending and reserves stock from the earliest-expiring batches first.
 */
@Component
@Slf4j
public class FefoInventoryHandler implements InventoryHandler {

    @Override
    public String getType() {
        return "FEFO";
    }

    @Override
    public List<InventoryBatch> getSortedBatches(List<InventoryBatch> batches) {
        log.debug("Sorting {} batches using FEFO strategy (by expiry date)", batches.size());
        List<InventoryBatch> sorted = batches.stream()
                .sorted(Comparator.comparing(InventoryBatch::getExpiryDate))
                .toList();
        log.debug("Batches sorted by expiry date");
        return sorted;
    }

    @Override
    public List<Long> reserveStock(List<InventoryBatch> sortedBatches, int quantity) {
        log.debug("Reserving {} units from {} batches using FEFO strategy", quantity, sortedBatches.size());
        List<Long> reservedBatchIds = new ArrayList<>();
        int remaining = quantity;

        for (InventoryBatch batch : sortedBatches) {
            if (remaining <= 0) break;
            if (batch.getQuantity() <= 0) continue;

            int deduction = Math.min(batch.getQuantity(), remaining);
            batch.setQuantity(batch.getQuantity() - deduction);
            remaining -= deduction;
            reservedBatchIds.add(batch.getBatchId());
            log.debug("Reserved {} units from batch ID: {}, remaining to reserve: {}", 
                    deduction, batch.getBatchId(), remaining);
        }

        if (remaining > 0) {
            log.error("Insufficient stock. Short by {} units", remaining);
            throw new InsufficientStockException(
                    "Insufficient stock. Short by " + remaining + " units.");
        }

        log.info("Successfully reserved {} units from {} batches: {}", quantity, reservedBatchIds.size(), reservedBatchIds);
        return reservedBatchIds;
    }
}
