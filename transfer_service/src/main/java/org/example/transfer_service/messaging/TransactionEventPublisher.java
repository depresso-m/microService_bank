package org.example.transfer_service.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.transfer_service.domain.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class TransactionEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(TransactionEventPublisher.class);
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;
    private final String exchange;
    private final String routingKey;

    public TransactionEventPublisher(
            RabbitTemplate rabbitTemplate,
            ObjectMapper objectMapper,
            @Value("${rabbitmq.exchange.transaction-events}") String exchange,
            @Value("${rabbitmq.routing-key.transaction-events}") String routingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    public void publishTransactionCreated(Transaction transaction) {
        publishEvent(transaction, "CREATED", null);
    }

    public void publishTransactionExecuted(Transaction transaction) {
        publishEvent(transaction, "EXECUTED", null);
    }

    public void publishTransactionCancelled(Transaction transaction, String reason) {
        publishEvent(transaction, "CANCELLED", reason);
    }

    private void publishEvent(Transaction transaction, String eventType, String reason) {
        try {
            TransactionEvent event = new TransactionEvent(
                    transaction.getId(),
                    transaction.getSourceAccountId(),
                    transaction.getDestinationAccountId(),
                    transaction.getAmount(),
                    transaction.getCurrency(),
                    eventType,
                    reason
            );
            String message = objectMapper.writeValueAsString(event);
            rabbitTemplate.convertAndSend(exchange, routingKey, message);
            log.info("Published transaction event: {} for transaction {}", eventType, transaction.getId());
        } catch (Exception e) {
            log.error("Failed to publish transaction event: {} for transaction {}", eventType, transaction.getId(), e);
        }
    }
}

