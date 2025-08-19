package br.com.profdinho.ecommerce.messaging;

import br.com.profdinho.ecommerce.config.RabbitMQConfig;
import br.com.profdinho.ecommerce.dto.OrderEventDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class DlqListener {
    private static final Logger logger = LoggerFactory.getLogger(DlqListener.class);

    @RabbitListener(queues = RabbitMQConfig.ORDER_QUEUE_DLQ)
    public void handleFailedMessage(Message message, Channel channel) {
        OrderEventDTO orderEvent = null;
        try {
            orderEvent = (OrderEventDTO) new ObjectMapper()
                    .readValue(message.getBody(), OrderEventDTO.class);

            MDC.put("correlationId", orderEvent.getCorrelationId());
            logger.error("Received message in DLQ: {}", orderEvent.getOrderId());
            logger.error("Headers: {}", message.getMessageProperties().getHeaders());

            notifyAdmin(orderEvent);

            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            logger.error("Error processing DLQ message", e);
        } finally {
            if (orderEvent != null) {
                MDC.remove("correlationId");
            }
        }
    }

    private void notifyAdmin(OrderEventDTO orderEvent) {
        logger.warn("ADMIN NOTIFICATION: Order {} failed processing", orderEvent.getOrderId());
    }
}
