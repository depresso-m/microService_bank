package org.example.transfer_service.service;

import org.example.transfer_service.domain.Transaction;
import org.example.transfer_service.domain.TransactionStatus;
import org.example.transfer_service.domain.TransferType;
import org.example.transfer_service.repository.TransactionRepository;
import org.example.transfer_service.repository.TransactionHistoryRepository;
import org.example.transfer_service.domain.TransactionHistory;
import org.example.transfer_service.service.errors.BadRequestException;
import org.example.transfer_service.service.errors.ConflictException;
import org.example.transfer_service.service.errors.NotFoundException;
import org.example.transfer_service.messaging.TransactionEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Service
public class TransactionService {

    private final TransactionRepository repository;
    private final TransactionHistoryRepository historyRepository;
    private final TransactionEventPublisher eventPublisher;

    public TransactionService(TransactionRepository repository,
                              TransactionHistoryRepository historyRepository,
                              TransactionEventPublisher eventPublisher) {
        this.repository = repository;
        this.historyRepository = historyRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Transaction create(String sourceAccountId,
                              String destinationAccountId,
                              BigDecimal amount,
                              String currency,
                              String type,
                              String description) {
        validateCreate(sourceAccountId, destinationAccountId, amount, currency, type);
        TransferType transferType = parseType(type);
        Transaction tx = Transaction.builder()
                .sourceAccountId(sourceAccountId)
                .destinationAccountId(destinationAccountId)
                .amount(amount)
                .currency(currency.toUpperCase())
                .type(transferType)
                .status(TransactionStatus.PENDING)
                .description(description)
                .build();
        Transaction saved = repository.save(tx);
        historyRepository.save(TransactionHistory.builder()
                .transactionId(saved.getId())
                .fromStatus(TransactionStatus.PENDING)
                .toStatus(TransactionStatus.PENDING)
                .eventType("CREATED")
                .note(truncate(description, 512))
                .build());
        eventPublisher.publishTransactionCreated(saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public Transaction get(UUID id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Transaction not found"));
    }

    @Transactional(readOnly = true)
    public java.util.List<TransactionHistory> getHistory(UUID id) {
        // will throw if not found
        get(id);
        return historyRepository.findAllByTransactionIdOrderByOccurredAtAsc(id);
    }

    @Transactional
    public Transaction execute(UUID id) {
        Transaction tx = get(id);
        if (tx.getStatus() == TransactionStatus.COMPLETED) {
            return tx; // idempotent
        }
        if (tx.getStatus() == TransactionStatus.CANCELLED) {
            throw new ConflictException("Cannot execute a cancelled transaction");
        }
        if (tx.getStatus() == TransactionStatus.FAILED) {
            throw new ConflictException("Cannot execute a failed transaction");
        }
        if (tx.getStatus() != TransactionStatus.PENDING && tx.getStatus() != TransactionStatus.PROCESSING) {
            throw new ConflictException("Invalid status for execution: " + tx.getStatus());
        }

        // Here would be the integration with account/balance services.
        // For now, we simulate success and mark as COMPLETED.
        TransactionStatus from = tx.getStatus();
        tx.setStatus(TransactionStatus.COMPLETED);
        tx.setExecutedAt(OffsetDateTime.now());
        Transaction saved = repository.save(tx);
        historyRepository.save(TransactionHistory.builder()
                .transactionId(saved.getId())
                .fromStatus(from)
                .toStatus(TransactionStatus.COMPLETED)
                .eventType("EXECUTED")
                .note(null)
                .build());
        eventPublisher.publishTransactionExecuted(saved);
        return saved;
    }

    @Transactional
    public Transaction cancel(UUID id, String reason) {
        Transaction tx = get(id);
        if (tx.getStatus() == TransactionStatus.CANCELLED) {
            return tx; // idempotent
        }
        if (tx.getStatus() == TransactionStatus.COMPLETED) {
            throw new ConflictException("Cannot cancel a completed transaction");
        }
        if (tx.getStatus() == TransactionStatus.FAILED) {
            throw new ConflictException("Cannot cancel a failed transaction");
        }
        if (tx.getStatus() != TransactionStatus.PENDING && tx.getStatus() != TransactionStatus.PROCESSING) {
            throw new ConflictException("Invalid status for cancellation: " + tx.getStatus());
        }
        TransactionStatus from = tx.getStatus();
        tx.setStatus(TransactionStatus.CANCELLED);
        tx.setCancelledAt(OffsetDateTime.now());
        tx.setCancellationReason(truncate(reason, 512));
        Transaction saved = repository.save(tx);
        historyRepository.save(TransactionHistory.builder()
                .transactionId(saved.getId())
                .fromStatus(from)
                .toStatus(TransactionStatus.CANCELLED)
                .eventType("CANCELLED")
                .note(truncate(reason, 512))
                .build());
        eventPublisher.publishTransactionCancelled(saved, reason);
        return saved;
    }

    private void validateCreate(String sourceAccountId,
                                String destinationAccountId,
                                BigDecimal amount,
                                String currency,
                                String type) {
        if (isBlank(sourceAccountId) || isBlank(destinationAccountId)) {
            throw new BadRequestException("Account ids must be provided");
        }
        if (Objects.equals(sourceAccountId, destinationAccountId)) {
            throw new BadRequestException("Source and destination accounts must differ");
        }
        if (amount == null || amount.compareTo(new BigDecimal("0.01")) < 0) {
            throw new BadRequestException("Amount must be >= 0.01");
        }
        if (isBlank(currency) || currency.length() != 3) {
            throw new BadRequestException("Currency must be a 3-letter code");
        }
        parseType(type);
    }

    private TransferType parseType(String type) {
        try {
            return TransferType.valueOf(type.trim().toUpperCase());
        } catch (Exception ex) {
            throw new BadRequestException("Unknown transfer type: " + type);
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String truncate(String s, int max) {
        if (s == null) return null;
        return s.length() <= max ? s : s.substring(0, max);
    }
}


