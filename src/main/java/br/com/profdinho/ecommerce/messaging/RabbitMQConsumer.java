package br.com.profdinho.ecommerce.messaging;

import br.com.profdinho.ecommerce.config.RabbitMQConfig;
import br.com.profdinho.ecommerce.dto.OrderEventDTO;
import br.com.profdinho.ecommerce.service.EventHandlerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class RabbitMQConsumer {

    private static final Logger logger = LoggerFactory.getLogger(RabbitMQConsumer.class);

    @RabbitListener(queues = RabbitMQConfig.ORDER_QUEUE)
    public void receiveOrderEvent(OrderEventDTO orderEvent) {
        MDC.put("correlationId", orderEvent.getCorrelationId());
        logger.info("Received order event: {}", orderEvent.getOrderId());

        try {
            eventHandlerService.processInitialOrderEvent(orderEvent);
            logger.info("Order processed successfully: {}", orderEvent.getOrderId());
        } catch (Exception e) {
            logger.error("Error processing order event: {}", orderEvent.getOrderId(), e);
            throw e;
        } finally {
            MDC.remove("correlationId");
        }
    }

    private final EventHandlerService eventHandlerService;

    public RabbitMQConsumer(EventHandlerService eventHandlerService) {
        this.eventHandlerService = eventHandlerService;
    }
}
