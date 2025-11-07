package org.example.transfer_service.service;

import org.example.transfer_service.domain.Transaction;
import org.example.transfer_service.domain.TransactionHistory;
import org.example.transfer_service.domain.TransactionStatus;
import org.example.transfer_service.domain.TransferType;
import org.example.transfer_service.messaging.TransactionEventPublisher;
import org.example.transfer_service.repository.TransactionHistoryRepository;
import org.example.transfer_service.repository.TransactionRepository;
import org.example.transfer_service.service.errors.BadRequestException;
import org.example.transfer_service.service.errors.ConflictException;
import org.example.transfer_service.service.errors.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository repository;

    @Mock
    private TransactionHistoryRepository historyRepository;

    @Mock
    private TransactionEventPublisher eventPublisher;

    @InjectMocks
    private TransactionService service;

    private Transaction testTransaction;

    @BeforeEach
    void setUp() {
        testTransaction = Transaction.builder()
                .id(UUID.randomUUID())
                .sourceAccountId("ACC001")
                .destinationAccountId("ACC002")
                .amount(new BigDecimal("100.00"))
                .currency("USD")
                .type(TransferType.INTERNAL)
                .status(TransactionStatus.PENDING)
                .build();
    }

    @Test
    void testCreateTransaction_Success() {
        when(repository.save(any(Transaction.class))).thenReturn(testTransaction);

        Transaction result = service.create(
                "ACC001",
                "ACC002",
                new BigDecimal("100.00"),
                "USD",
                "INTERNAL",
                "Test transfer"
        );

        assertNotNull(result);
        assertEquals("ACC001", result.getSourceAccountId());
        assertEquals("ACC002", result.getDestinationAccountId());
        verify(repository, times(1)).save(any(Transaction.class));
        verify(historyRepository, times(1)).save(any(TransactionHistory.class));
        verify(eventPublisher, times(1)).publishTransactionCreated(any(Transaction.class));
    }

    @Test
    void testCreateTransaction_InvalidAmount() {
        assertThrows(BadRequestException.class, () -> {
            service.create("ACC001", "ACC002", new BigDecimal("0.00"), "USD", "INTERNAL", "Test");
        });
    }

    @Test
    void testCreateTransaction_SameAccounts() {
        assertThrows(BadRequestException.class, () -> {
            service.create("ACC001", "ACC001", new BigDecimal("100.00"), "USD", "INTERNAL", "Test");
        });
    }

    @Test
    void testGetTransaction_Success() {
        when(repository.findById(testTransaction.getId())).thenReturn(Optional.of(testTransaction));

        Transaction result = service.get(testTransaction.getId());

        assertNotNull(result);
        assertEquals(testTransaction.getId(), result.getId());
    }

    @Test
    void testGetTransaction_NotFound() {
        when(repository.findById(any(UUID.class))).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> {
            service.get(UUID.randomUUID());
        });
    }

    @Test
    void testExecuteTransaction_Success() {
        when(repository.findById(testTransaction.getId())).thenReturn(Optional.of(testTransaction));
        when(repository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Transaction result = service.execute(testTransaction.getId());

        assertEquals(TransactionStatus.COMPLETED, result.getStatus());
        assertNotNull(result.getExecutedAt());
        verify(repository, times(1)).save(any(Transaction.class));
        verify(eventPublisher, times(1)).publishTransactionExecuted(any(Transaction.class));
    }

    @Test
    void testExecuteTransaction_AlreadyCompleted() {
        testTransaction.setStatus(TransactionStatus.COMPLETED);
        when(repository.findById(testTransaction.getId())).thenReturn(Optional.of(testTransaction));

        Transaction result = service.execute(testTransaction.getId());

        assertEquals(TransactionStatus.COMPLETED, result.getStatus());
        verify(repository, never()).save(any(Transaction.class));
    }

    @Test
    void testExecuteTransaction_Cancelled() {
        testTransaction.setStatus(TransactionStatus.CANCELLED);
        when(repository.findById(testTransaction.getId())).thenReturn(Optional.of(testTransaction));

        assertThrows(ConflictException.class, () -> {
            service.execute(testTransaction.getId());
        });
    }

    @Test
    void testCancelTransaction_Success() {
        when(repository.findById(testTransaction.getId())).thenReturn(Optional.of(testTransaction));
        when(repository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Transaction result = service.cancel(testTransaction.getId(), "User request");

        assertEquals(TransactionStatus.CANCELLED, result.getStatus());
        assertNotNull(result.getCancelledAt());
        verify(repository, times(1)).save(any(Transaction.class));
        verify(eventPublisher, times(1)).publishTransactionCancelled(any(Transaction.class), anyString());
    }

    @Test
    void testCancelTransaction_AlreadyCancelled() {
        testTransaction.setStatus(TransactionStatus.CANCELLED);
        when(repository.findById(testTransaction.getId())).thenReturn(Optional.of(testTransaction));

        Transaction result = service.cancel(testTransaction.getId(), "Reason");

        assertEquals(TransactionStatus.CANCELLED, result.getStatus());
        verify(repository, never()).save(any(Transaction.class));
    }

    @Test
    void testCancelTransaction_Completed() {
        testTransaction.setStatus(TransactionStatus.COMPLETED);
        when(repository.findById(testTransaction.getId())).thenReturn(Optional.of(testTransaction));

        assertThrows(ConflictException.class, () -> {
            service.cancel(testTransaction.getId(), "Reason");
        });
    }
}

