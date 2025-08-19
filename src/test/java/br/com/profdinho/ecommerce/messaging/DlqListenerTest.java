package br.com.profdinho.ecommerce.messaging;

import br.com.profdinho.ecommerce.dto.OrderEventDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.core.MessageProperties;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.amqp.core.Message;

import static org.mockito.Mockito.*;

class DlqListenerTest {

    private final DlqListener dlqListener = new DlqListener();

    @Test
    void testHandleFailedMessage() throws Exception {
        // Arrange
        ObjectMapper objectMapper = new ObjectMapper();
        MessageProperties messageProperties = new MessageProperties();
        OrderEventDTO orderEvent = new OrderEventDTO();
        orderEvent.setOrderId("1");
        orderEvent.setCustomerId("123");

        Message message = mock(Message.class);
        Channel channel = mock(Channel.class);

        when(message.getBody()).thenReturn(objectMapper.writeValueAsBytes(orderEvent));
        when(message.getMessageProperties()).thenReturn(messageProperties);

        // Act
        dlqListener.handleFailedMessage(message, channel);

        // Assert
        verify(channel, times(1)).basicAck(anyLong(), eq(false));
    }
}