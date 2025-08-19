package br.com.profdinho.ecommerce.controller;

import br.com.profdinho.ecommerce.dto.OrderRequestDTO;
import br.com.profdinho.ecommerce.dto.OrderResponseDTO;
import br.com.profdinho.ecommerce.service.OrderProcessingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderProcessingService orderProcessingService;

    public OrderController(OrderProcessingService orderProcessingService) {
        this.orderProcessingService = orderProcessingService;
    }

    @PostMapping
    public ResponseEntity<OrderResponseDTO> placeOrder(@Valid @RequestBody OrderRequestDTO orderRequest) {
        OrderResponseDTO response = orderProcessingService.processOrder(orderRequest);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }
}
