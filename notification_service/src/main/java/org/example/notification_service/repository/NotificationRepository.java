package org.example.notification_service.repository;

import org.example.notification_service.domain.Notification;
import org.example.notification_service.domain.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    List<Notification> findByRecipientIdOrderByCreatedAtDesc(String recipientId);
    List<Notification> findByRecipientIdAndStatusOrderByCreatedAtDesc(String recipientId, NotificationStatus status);
    long countByRecipientIdAndStatus(String recipientId, NotificationStatus status);
}

