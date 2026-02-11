package com.koerber.order.client;

import com.koerber.order.dto.InventoryResponse;
import com.koerber.order.dto.InventoryUpdateRequest;
import com.koerber.order.dto.InventoryUpdateResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class InventoryClient {

    private final RestTemplate restTemplate;

    @Value("${inventory.service.url}")
    private String inventoryServiceUrl;

    public InventoryResponse getInventory(Long productId) {
        return restTemplate.getForObject(
                inventoryServiceUrl + "/inventory/" + productId,
                InventoryResponse.class
        );
    }

    public InventoryUpdateResponse updateInventory(InventoryUpdateRequest request) {
        return restTemplate.postForObject(
                inventoryServiceUrl + "/inventory/update",
                request,
                InventoryUpdateResponse.class
        );
    }
}
