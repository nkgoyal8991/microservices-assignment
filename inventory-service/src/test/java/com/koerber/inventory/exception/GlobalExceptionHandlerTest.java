package com.koerber.inventory.exception;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    @InjectMocks
    private GlobalExceptionHandler globalExceptionHandler;

    @Test
    void handleProductNotFound_shouldReturnNotFound() {
        // Given
        ProductNotFoundException exception = new ProductNotFoundException("Product not found with ID: 9999");

        // When
        ResponseEntity<Map<String, Object>> response = globalExceptionHandler.handleProductNotFound(exception);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().get("status"));
        assertEquals("Not Found", response.getBody().get("error"));
        assertEquals("Product not found with ID: 9999", response.getBody().get("message"));
        assertNotNull(response.getBody().get("timestamp"));
    }

    @Test
    void handleInsufficientStock_shouldReturnBadRequest() {
        // Given
        InsufficientStockException exception = new InsufficientStockException("Insufficient stock for product 1002");

        // When
        ResponseEntity<Map<String, Object>> response = globalExceptionHandler.handleInsufficientStock(exception);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().get("status"));
        assertEquals("Bad Request", response.getBody().get("error"));
        assertEquals("Insufficient stock for product 1002", response.getBody().get("message"));
        assertNotNull(response.getBody().get("timestamp"));
    }
}
