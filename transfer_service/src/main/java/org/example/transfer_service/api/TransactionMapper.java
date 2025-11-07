package org.example.transfer_service.api;

import org.example.transfer_service.api.dto.TransactionResponse;
import org.example.transfer_service.domain.Transaction;

public final class TransactionMapper {
    private TransactionMapper() {}

    public static TransactionResponse toResponse(Transaction tx) {
        return new TransactionResponse(
                tx.getId(),
                tx.getSourceAccountId(),
                tx.getDestinationAccountId(),
                tx.getAmount(),
                tx.getCurrency(),
                tx.getType().name(),
                tx.getStatus().name(),
                tx.getCreatedAt(),
                tx.getUpdatedAt(),
                tx.getExecutedAt(),
                tx.getCancelledAt(),
                tx.getDescription(),
                tx.getCancellationReason()
        );
    }
}



