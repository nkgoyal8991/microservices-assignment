package com.koerber.inventory.controller;

import com.koerber.inventory.dto.InventoryResponse;
import com.koerber.inventory.dto.InventoryUpdateRequest;
import com.koerber.inventory.dto.InventoryUpdateResponse;
import com.koerber.inventory.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Inventory", description = "Inventory management APIs")
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/{productId}")
    @Operation(summary = "Get inventory batches", description = "Returns inventory batches sorted by expiry date for a given product")
    public ResponseEntity<InventoryResponse> getInventory(@PathVariable Long productId) {
        log.info("REST request to get inventory for productId: {}", productId);
        InventoryResponse response = inventoryService.getInventoryByProductId(productId);
        log.debug("Returning inventory response for productId: {}", productId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/update")
    @Operation(summary = "Update inventory", description = "Updates inventory after an order is placed")
    public ResponseEntity<InventoryUpdateResponse> updateInventory(@RequestBody InventoryUpdateRequest request) {
        log.info("REST request to update inventory for productId: {}, quantity: {}", 
                request.getProductId(), request.getQuantity());
        InventoryUpdateResponse response = inventoryService.updateInventory(request);
        log.debug("Inventory update completed for productId: {}", request.getProductId());
        return ResponseEntity.ok(response);
    }
}
