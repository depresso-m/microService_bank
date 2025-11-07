package org.example.notification_service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.queue.transaction-events}")
    private String transactionEventsQueue;

    @Value("${rabbitmq.exchange.transaction-events}")
    private String transactionEventsExchange;

    @Value("${rabbitmq.routing-key.transaction-events}")
    private String transactionEventsRoutingKey;

    @Bean
    public DirectExchange transactionEventsExchange() {
        return new DirectExchange(transactionEventsExchange, true, false);
    }

    @Bean
    public Queue transactionEventsQueue() {
        return new Queue(transactionEventsQueue, true);
    }

    @Bean
    public Binding transactionEventsBinding() {
        return BindingBuilder.bind(transactionEventsQueue())
                .to(transactionEventsExchange())
                .with(transactionEventsRoutingKey);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}

