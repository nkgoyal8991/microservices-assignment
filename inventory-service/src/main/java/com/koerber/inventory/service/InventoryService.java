package com.koerber.inventory.service;

import com.koerber.inventory.dto.InventoryResponse;
import com.koerber.inventory.dto.InventoryUpdateRequest;
import com.koerber.inventory.dto.InventoryUpdateResponse;

public interface InventoryService {

    InventoryResponse getInventoryByProductId(Long productId);

    InventoryUpdateResponse updateInventory(InventoryUpdateRequest request);
}
