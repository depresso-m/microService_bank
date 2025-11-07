package org.example.notification_service.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.notification_service.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class TransactionEventListener {

    private static final Logger log = LoggerFactory.getLogger(TransactionEventListener.class);
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    public TransactionEventListener(NotificationService notificationService, ObjectMapper objectMapper) {
        this.notificationService = notificationService;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "${rabbitmq.queue.transaction-events}")
    public void handleTransactionEvent(String message) {
        try {
            log.info("Received transaction event: {}", message);
            TransactionEvent event = objectMapper.readValue(message, TransactionEvent.class);
            
            String recipientId = event.sourceAccountId();
            String title = "";
            String notificationMessage = "";
            String type = "TRANSACTION";

            switch (event.eventType()) {
                case "CREATED":
                    title = "Transaction Created";
                    notificationMessage = String.format(
                            "Transaction %s has been created. Amount: %s %s",
                            event.transactionId(),
                            event.amount(),
                            event.currency()
                    );
                    break;
                case "EXECUTED":
                    title = "Transaction Executed";
                    notificationMessage = String.format(
                            "Transaction %s has been executed successfully. Amount: %s %s",
                            event.transactionId(),
                            event.amount(),
                            event.currency()
                    );
                    break;
                case "CANCELLED":
                    title = "Transaction Cancelled";
                    notificationMessage = String.format(
                            "Transaction %s has been cancelled. Reason: %s",
                            event.transactionId(),
                            event.reason() != null ? event.reason() : "No reason provided"
                    );
                    break;
                default:
                    log.warn("Unknown event type: {}", event.eventType());
                    return;
            }

            notificationService.create(
                    recipientId,
                    type,
                    title,
                    notificationMessage,
                    event.transactionId().toString()
            );

            // Also notify destination account for executed transactions
            if ("EXECUTED".equals(event.eventType())) {
                notificationService.create(
                        event.destinationAccountId(),
                        type,
                        "Incoming Transaction",
                        String.format(
                                "You received %s %s from account %s. Transaction ID: %s",
                                event.amount(),
                                event.currency(),
                                event.sourceAccountId(),
                                event.transactionId()
                        ),
                        event.transactionId().toString()
                );
            }

        } catch (Exception e) {
            log.error("Error processing transaction event: {}", message, e);
        }
    }
}

