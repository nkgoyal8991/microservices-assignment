package com.koerber.inventory.service.impl;

import com.koerber.inventory.dto.BatchDto;
import com.koerber.inventory.dto.InventoryResponse;
import com.koerber.inventory.dto.InventoryUpdateRequest;
import com.koerber.inventory.dto.InventoryUpdateResponse;
import com.koerber.inventory.exception.ProductNotFoundException;
import com.koerber.inventory.factory.InventoryHandler;
import com.koerber.inventory.factory.InventoryHandlerFactory;
import com.koerber.inventory.model.InventoryBatch;
import com.koerber.inventory.repository.InventoryBatchRepository;
import com.koerber.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl implements InventoryService {

    private final InventoryBatchRepository repository;
    private final InventoryHandlerFactory handlerFactory;

    @Override
    public InventoryResponse getInventoryByProductId(Long productId) {
        log.info("Fetching inventory for productId: {}", productId);
        
        InventoryHandler handler = handlerFactory.getDefaultHandler();
        List<InventoryBatch> batches = repository.findByProductIdOrderByExpiryDateAsc(productId);

        if (batches.isEmpty()) {
            log.warn("Product not found with ID: {}", productId);
            throw new ProductNotFoundException("Product not found with ID: " + productId);
        }

        log.debug("Found {} batches for productId: {}", batches.size(), productId);
        List<InventoryBatch> sortedBatches = handler.getSortedBatches(batches);

        List<BatchDto> batchDtos = sortedBatches.stream()
                .map(b -> BatchDto.builder()
                        .batchId(b.getBatchId())
                        .quantity(b.getQuantity())
                        .expiryDate(b.getExpiryDate())
                        .build())
                .toList();

        log.info("Successfully retrieved inventory for productId: {} with {} batches", productId, batchDtos.size());
        return InventoryResponse.builder()
                .productId(productId)
                .productName(sortedBatches.get(0).getProductName())
                .batches(batchDtos)
                .build();
    }

    @Override
    @Transactional
    public InventoryUpdateResponse updateInventory(InventoryUpdateRequest request) {
        log.info("Updating inventory for productId: {}, quantity: {}", request.getProductId(), request.getQuantity());
        
        InventoryHandler handler = handlerFactory.getDefaultHandler();
        List<InventoryBatch> batches = repository.findByProductIdOrderByExpiryDateAsc(request.getProductId());

        if (batches.isEmpty()) {
            log.warn("Product not found with ID: {} during inventory update", request.getProductId());
            throw new ProductNotFoundException("Product not found with ID: " + request.getProductId());
        }

        List<InventoryBatch> sortedBatches = handler.getSortedBatches(batches);
        log.debug("Reserving {} units from {} batches for productId: {}", 
                request.getQuantity(), sortedBatches.size(), request.getProductId());
        
        List<Long> reservedBatchIds = handler.reserveStock(sortedBatches, request.getQuantity());

        repository.saveAll(sortedBatches);
        
        log.info("Successfully updated inventory for productId: {}, reserved from batches: {}", 
                request.getProductId(), reservedBatchIds);

        return InventoryUpdateResponse.builder()
                .productId(request.getProductId())
                .productName(sortedBatches.get(0).getProductName())
                .quantityReserved(request.getQuantity())
                .reservedFromBatchIds(reservedBatchIds)
                .message("Inventory updated successfully.")
                .build();
    }
}
