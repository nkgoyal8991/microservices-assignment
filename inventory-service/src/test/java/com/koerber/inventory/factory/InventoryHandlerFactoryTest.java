package com.koerber.inventory.factory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryHandlerFactoryTest {

    @Mock
    private InventoryHandler fefoHandler;

    @Mock
    private InventoryHandler lifoHandler;

    private InventoryHandlerFactory factory;

    @BeforeEach
    void setUp() {
        when(fefoHandler.getType()).thenReturn("FEFO");
        when(lifoHandler.getType()).thenReturn("LIFO");
        
        List<InventoryHandler> handlers = List.of(fefoHandler, lifoHandler);
        factory = new InventoryHandlerFactory(handlers);
    }

    @Test
    void getHandler_shouldReturnCorrectHandlerForFefo() {
        // When
        InventoryHandler handler = factory.getHandler("FEFO");

        // Then
        assertNotNull(handler);
        assertEquals(fefoHandler, handler);
        assertEquals("FEFO", handler.getType());
    }

    @Test
    void getHandler_shouldReturnCorrectHandlerForLifo() {
        // When
        InventoryHandler handler = factory.getHandler("LIFO");

        // Then
        assertNotNull(handler);
        assertEquals(lifoHandler, handler);
        assertEquals("LIFO", handler.getType());
    }

    @Test
    void getHandler_shouldReturnFefoHandlerForUnknownType() {
        // When
        InventoryHandler handler = factory.getHandler("UNKNOWN_TYPE");

        // Then
        assertNotNull(handler);
        assertEquals(fefoHandler, handler);
        assertEquals("FEFO", handler.getType());
    }

    @Test
    void getHandler_shouldReturnFefoHandlerForNullType() {
        // When
        InventoryHandler handler = factory.getHandler(null);

        // Then
        assertNotNull(handler);
        assertEquals(fefoHandler, handler);
    }

    @Test
    void getDefaultHandler_shouldReturnFefoHandler() {
        // When
        InventoryHandler handler = factory.getDefaultHandler();

        // Then
        assertNotNull(handler);
        assertEquals(fefoHandler, handler);
        assertEquals("FEFO", handler.getType());
    }
}
