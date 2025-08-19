package br.com.profdinho.ecommerce.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;
import org.springframework.amqp.rabbit.retry.RepublishMessageRecoverer;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.boot.autoconfigure.amqp.SimpleRabbitListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.interceptor.RetryInterceptorBuilder;
import org.springframework.retry.interceptor.RetryOperationsInterceptor;

@Configuration
public class RabbitMQConfig {

    public static final String ORDER_QUEUE = "order.queue";
    public static final String ORDER_EXCHANGE = "order.exchange";
    public static final String ORDER_ROUTING_KEY = "order.routingkey";
    public static final String ORDER_QUEUE_RETRY = "order.queue.retry";
    public static final String ORDER_EXCHANGE_RETRY = "order.exchange.retry";
    public static final String ORDER_QUEUE_DLQ = "order.queue.dlq";
    public static final String ORDER_EXCHANGE_DLQ = "order.exchange.dlq";

    @Bean
    public Queue orderQueue() {
        return QueueBuilder.durable(ORDER_QUEUE)
                .deadLetterExchange(ORDER_EXCHANGE_RETRY)
                .deadLetterRoutingKey(ORDER_QUEUE_RETRY)
                .build();
    }

    @Bean
    public DirectExchange orderExchange() {
        return new DirectExchange(ORDER_EXCHANGE);
    }

    @Bean
    public Binding binding(Queue orderQueue, DirectExchange orderExchange) {
        return BindingBuilder.bind(orderQueue)
                .to(orderExchange)
                .with(ORDER_ROUTING_KEY);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public AmqpTemplate amqpTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter());
        return rabbitTemplate;
    }

    @Bean
    public Queue retryQueue() {
        return QueueBuilder.durable(ORDER_QUEUE_RETRY)
                .deadLetterExchange(ORDER_EXCHANGE)
                .deadLetterRoutingKey(ORDER_ROUTING_KEY)
                .ttl(5000)
                .build();
    }

    @Bean
    public DirectExchange retryExchange() {
        return new DirectExchange(ORDER_EXCHANGE_RETRY);
    }

    @Bean
    public Binding retryBinding(Queue retryQueue, DirectExchange retryExchange) {
        return BindingBuilder.bind(retryQueue)
                .to(retryExchange)
                .with(ORDER_QUEUE_RETRY);
    }

    @Bean
    public MessageRecoverer messageRecoverer(RabbitTemplate rabbitTemplate) {
        return new RepublishMessageRecoverer(
                rabbitTemplate,
                ORDER_EXCHANGE_RETRY,
                ORDER_QUEUE_RETRY
        );
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            SimpleRabbitListenerContainerFactoryConfigurer configurer,
            RabbitTemplate rabbitTemplate) {

        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        configurer.configure(factory, connectionFactory);

        factory.setAdviceChain(retryInterceptor(rabbitTemplate));

        return factory;
    }

    @Bean
    public RetryOperationsInterceptor retryInterceptor(RabbitTemplate rabbitTemplate) {
        return RetryInterceptorBuilder.stateless()
                .maxAttempts(4)
                .backOffOptions(2000, 2.0, 50000)
                .recoverer((args, throwable) -> {
                    messageRecoverer(rabbitTemplate).recover((org.springframework.amqp.core.Message) args[1], (Throwable) args[0]);
                    return null;
                })
                .build();
    }

    @Bean
    public Queue dlq() {
        return new Queue(ORDER_QUEUE_DLQ, true);
    }

    @Bean
    public DirectExchange dlqExchange() {
        return new DirectExchange(ORDER_EXCHANGE_DLQ);
    }

    @Bean
    public Binding dlqBinding(Queue dlq, DirectExchange dlqExchange) {
        return BindingBuilder.bind(dlq)
                .to(dlqExchange)
                .with(ORDER_QUEUE_DLQ);
    }

    @Bean
    public MessageRecoverer messageRecovererDlq(RabbitTemplate rabbitTemplate) {
        return new RepublishMessageRecoverer(
                rabbitTemplate,
                ORDER_EXCHANGE_DLQ,
                ORDER_QUEUE_DLQ
        );
    }
}