package com.koerber.order;

import com.koerber.order.client.InventoryClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@SpringBootTest
class OrderServiceApplicationTests {

    @MockBean
    private InventoryClient inventoryClient;

    @Test
    void contextLoads() {
    }
}
