package org.example.transfer_service.api.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        String sourceAccountId,
        String destinationAccountId,
        BigDecimal amount,
        String currency,
        String type,
        String status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        OffsetDateTime executedAt,
        OffsetDateTime cancelledAt,
        String description,
        String cancellationReason
) {}



