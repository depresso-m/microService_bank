package org.example.notification_service.messaging;

import java.math.BigDecimal;
import java.util.UUID;

public record TransactionEvent(
        UUID transactionId,
        String sourceAccountId,
        String destinationAccountId,
        BigDecimal amount,
        String currency,
        String eventType,
        String reason
) {}

