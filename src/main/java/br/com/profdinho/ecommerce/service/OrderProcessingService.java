package br.com.profdinho.ecommerce.service;

import br.com.profdinho.ecommerce.dto.OrderEventDTO;
import br.com.profdinho.ecommerce.dto.OrderRequestDTO;
import br.com.profdinho.ecommerce.dto.OrderResponseDTO;
import br.com.profdinho.ecommerce.messaging.RabbitMQProducer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class OrderProcessingService {

    private final RabbitMQProducer rabbitMQProducer;

    public OrderProcessingService(RabbitMQProducer rabbitMQProducer) {
        this.rabbitMQProducer = rabbitMQProducer;
    }

    @Transactional
    public OrderResponseDTO processOrder(OrderRequestDTO orderRequest) {

        String orderId = UUID.randomUUID().toString();
        BigDecimal totalAmount = calculateTotal(orderRequest);

        OrderEventDTO orderEvent = new OrderEventDTO(
                orderId,
                UUID.randomUUID().toString(),
                orderRequest.getCustomerId(),
                orderRequest.getItems(),
                totalAmount,
                LocalDateTime.now()
        );

        rabbitMQProducer.sendOrderEvent(orderEvent);

        return new OrderResponseDTO(
                orderId,
                "Order received and is being processed",
                totalAmount
        );
    }

    private BigDecimal calculateTotal(OrderRequestDTO orderRequest) {

        return orderRequest.getItems().stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
