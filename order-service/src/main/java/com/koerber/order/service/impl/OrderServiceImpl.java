package com.koerber.order.service.impl;

import com.koerber.order.client.InventoryClient;
import com.koerber.order.dto.*;
import com.koerber.order.exception.OrderProcessingException;
import com.koerber.order.model.Order;
import com.koerber.order.model.OrderStatus;
import com.koerber.order.repository.OrderRepository;
import com.koerber.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;

    @Override
    public OrderResponse placeOrder(OrderRequest request) {
        log.info("Placing order for productId: {}, quantity: {}", request.getProductId(), request.getQuantity());
        
        // 1. Check inventory availability
        log.debug("Checking inventory availability for productId: {}", request.getProductId());
        InventoryResponse inventory = inventoryClient.getInventory(request.getProductId());

        int totalAvailable = inventory.getBatches().stream()
                .mapToInt(InventoryBatchDto::getQuantity)
                .sum();

        log.debug("Total available stock for productId {}: {}", request.getProductId(), totalAvailable);

        if (totalAvailable < request.getQuantity()) {
            log.warn("Insufficient stock for productId: {}. Available: {}, Requested: {}", 
                    request.getProductId(), totalAvailable, request.getQuantity());
            throw new OrderProcessingException(
                    "Insufficient stock. Available: " + totalAvailable + ", Requested: " + request.getQuantity());
        }

        // 2. Update inventory (reserve stock)
        log.debug("Reserving {} units for productId: {}", request.getQuantity(), request.getProductId());
        InventoryUpdateRequest updateRequest = new InventoryUpdateRequest(
                request.getProductId(), request.getQuantity());
        InventoryUpdateResponse updateResponse = inventoryClient.updateInventory(updateRequest);

        // 3. Create order
        Order order = Order.builder()
                .productId(request.getProductId())
                .productName(inventory.getProductName())
                .quantity(request.getQuantity())
                .status(OrderStatus.PLACED)
                .orderDate(LocalDate.now())
                .build();

        Order savedOrder = orderRepository.save(order);
        log.info("Order placed successfully. OrderId: {}, ProductId: {}, Quantity: {}, Reserved from batches: {}", 
                savedOrder.getOrderId(), savedOrder.getProductId(), savedOrder.getQuantity(), 
                updateResponse.getReservedFromBatchIds());

        // 4. Return response
        return OrderResponse.builder()
                .orderId(savedOrder.getOrderId())
                .productId(savedOrder.getProductId())
                .productName(savedOrder.getProductName())
                .quantity(savedOrder.getQuantity())
                .status(savedOrder.getStatus().name())
                .reservedFromBatchIds(updateResponse.getReservedFromBatchIds())
                .message("Order placed. Inventory reserved.")
                .build();
    }
}
