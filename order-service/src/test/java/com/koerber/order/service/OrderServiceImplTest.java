package com.koerber.order.service;

import com.koerber.order.client.InventoryClient;
import com.koerber.order.dto.*;
import com.koerber.order.model.Order;
import com.koerber.order.repository.OrderRepository;
import com.koerber.order.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private InventoryClient inventoryClient;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void placeOrder_shouldCreateOrderAndReserveInventory() {
        Long productId = 1002L;
        OrderRequest request = new OrderRequest(productId, 3);

        InventoryResponse inventoryResponse = new InventoryResponse(
                productId, "Smartphone",
                List.of(new InventoryBatchDto(9L, 29, LocalDate.of(2026, 5, 31)),
                        new InventoryBatchDto(10L, 83, LocalDate.of(2026, 11, 15)))
        );

        InventoryUpdateResponse updateResponse = new InventoryUpdateResponse(
                productId, "Smartphone", 3, List.of(9L), "Inventory updated successfully."
        );

        when(inventoryClient.getInventory(productId)).thenReturn(inventoryResponse);
        when(inventoryClient.updateInventory(any(InventoryUpdateRequest.class))).thenReturn(updateResponse);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setOrderId(11L);
            return order;
        });

        OrderResponse response = orderService.placeOrder(request);

        assertEquals(11L, response.getOrderId());
        assertEquals(productId, response.getProductId());
        assertEquals("Smartphone", response.getProductName());
        assertEquals(3, response.getQuantity());
        assertEquals("PLACED", response.getStatus());
        assertEquals(List.of(9L), response.getReservedFromBatchIds());
        assertEquals("Order placed. Inventory reserved.", response.getMessage());

        verify(inventoryClient).getInventory(productId);
        verify(inventoryClient).updateInventory(any(InventoryUpdateRequest.class));
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void placeOrder_shouldThrowWhenInsufficientStock() {
        Long productId = 1002L;
        OrderRequest request = new OrderRequest(productId, 500);

        InventoryResponse inventoryResponse = new InventoryResponse(
                productId, "Smartphone",
                List.of(new InventoryBatchDto(9L, 29, LocalDate.of(2026, 5, 31)))
        );

        when(inventoryClient.getInventory(productId)).thenReturn(inventoryResponse);

        assertThrows(RuntimeException.class, () -> orderService.placeOrder(request));
        verify(orderRepository, never()).save(any());
    }
}
