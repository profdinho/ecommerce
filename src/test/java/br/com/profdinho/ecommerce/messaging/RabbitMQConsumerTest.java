package br.com.profdinho.ecommerce.messaging;

import br.com.profdinho.ecommerce.dto.OrderEventDTO;
import br.com.profdinho.ecommerce.service.EventHandlerService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

class RabbitMQConsumerTest {

    private final EventHandlerService eventHandlerService = Mockito.mock(EventHandlerService.class);
    private final RabbitMQConsumer rabbitMQConsumer = new RabbitMQConsumer(eventHandlerService);

    @Test
    void testReceiveOrderEvent_Success() {
        // Arrange
        OrderEventDTO orderEvent = new OrderEventDTO();
        orderEvent.setOrderId("1");
        orderEvent.setCustomerId("123");

        // Act
        rabbitMQConsumer.receiveOrderEvent(orderEvent);

        // Assert
        verify(eventHandlerService, times(1)).processInitialOrderEvent(orderEvent);
    }

    @Test
    void testReceiveOrderEvent_Exception() {
        // Arrange
        OrderEventDTO orderEvent = new OrderEventDTO();
        orderEvent.setOrderId("1");
        orderEvent.setCustomerId("123");

        doThrow(new RuntimeException("Error")).when(eventHandlerService).processInitialOrderEvent(orderEvent);

        // Act & Assert
        try {
            rabbitMQConsumer.receiveOrderEvent(orderEvent);
        } catch (Exception e) {
            // Expected exception
        }

        verify(eventHandlerService, times(1)).processInitialOrderEvent(orderEvent);
    }
}