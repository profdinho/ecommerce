package br.com.profdinho.ecommerce.messaging;

import br.com.profdinho.ecommerce.config.RabbitMQConfig;
import br.com.profdinho.ecommerce.dto.OrderEventDTO;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.mockito.Mockito.*;

class RabbitMQProducerTest {

    private final RabbitTemplate rabbitTemplate = Mockito.mock(RabbitTemplate.class);
    private final RabbitMQProducer rabbitMQProducer = new RabbitMQProducer(rabbitTemplate);

    @Test
    void testSendOrderEvent() {
        // Arrange
        OrderEventDTO orderEvent = new OrderEventDTO();
        orderEvent.setOrderId("1");
        orderEvent.setCustomerId("123");

        // Act
        rabbitMQProducer.sendOrderEvent(orderEvent);

        // Assert
        verify(rabbitTemplate, times(1)).convertAndSend(
                RabbitMQConfig.ORDER_EXCHANGE,
                RabbitMQConfig.ORDER_ROUTING_KEY,
                orderEvent
        );
    }
}