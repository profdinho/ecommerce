package br.com.profdinho.ecommerce.controller;

import br.com.profdinho.ecommerce.dto.OrderRequestDTO;
import br.com.profdinho.ecommerce.dto.OrderResponseDTO;
import br.com.profdinho.ecommerce.service.OrderProcessingService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;

class OrderControllerTest {

    private final OrderProcessingService orderProcessingService = Mockito.mock(OrderProcessingService.class);
    private final OrderController orderController = new OrderController(orderProcessingService);

    @Test
    void testPlaceOrder() {
        // Arrange
        OrderRequestDTO orderRequest = new OrderRequestDTO();
        OrderResponseDTO orderResponse = new OrderResponseDTO();
        Mockito.when(orderProcessingService.processOrder(any(OrderRequestDTO.class))).thenReturn(orderResponse);

        // Act
        ResponseEntity<OrderResponseDTO> response = orderController.placeOrder(orderRequest);

        // Assert
        assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());
        assertEquals(orderResponse, response.getBody());
    }
}