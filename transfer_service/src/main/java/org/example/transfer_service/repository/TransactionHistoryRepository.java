package org.example.transfer_service.repository;

import org.example.transfer_service.domain.TransactionHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TransactionHistoryRepository extends JpaRepository<TransactionHistory, UUID> {
    List<TransactionHistory> findAllByTransactionIdOrderByOccurredAtAsc(UUID transactionId);
}



