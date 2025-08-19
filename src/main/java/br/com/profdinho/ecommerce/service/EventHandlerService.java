package br.com.profdinho.ecommerce.service;

import br.com.profdinho.ecommerce.dto.OrderEventDTO;
import br.com.profdinho.ecommerce.model.Order;
import br.com.profdinho.ecommerce.model.OrderStatus;
import br.com.profdinho.ecommerce.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventHandlerService {

    private static final Logger logger = LoggerFactory.getLogger(EventHandlerService.class);

    private final OrderRepository orderRepository;

    public EventHandlerService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public void processInitialOrderEvent(OrderEventDTO orderEvent) {

        if (orderEvent.getCustomerId() == null || orderEvent.getItems() == null || orderEvent.getItems().isEmpty()) {
            throw new IllegalArgumentException("Invalid order event data");
        }

        if (orderRepository.existsById(orderEvent.getOrderId())) {
            logger.warn("Order with ID {} already exists. Skipping processing.", orderEvent.getOrderId());
            return;
        }

        Order order = new Order();
        order.setId(orderEvent.getOrderId());
        order.setCorrelationId(orderEvent.getCorrelationId());
        order.setCustomerId(orderEvent.getCustomerId());
        order.setTotalAmount(orderEvent.getTotalAmount());
        order.setStatus(OrderStatus.CREATED);

        orderRepository.save(order);

        logger.info("Order created with ID: {} | Status: {}", order.getId(), OrderStatus.CREATED);
    }
}
