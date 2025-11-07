package org.example.notification_service.service;

import org.example.notification_service.domain.Notification;
import org.example.notification_service.domain.NotificationStatus;
import org.example.notification_service.repository.NotificationRepository;
import org.example.notification_service.service.errors.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class NotificationService {

    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Notification create(String recipientId,
                              String type,
                              String title,
                              String message,
                              String relatedTransactionId) {
        Notification notification = Notification.builder()
                .recipientId(recipientId)
                .type(type)
                .title(title)
                .message(message)
                .status(NotificationStatus.UNREAD)
                .relatedTransactionId(relatedTransactionId)
                .build();
        return repository.save(notification);
    }

    @Transactional(readOnly = true)
    public Notification get(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Notification not found"));
    }

    @Transactional(readOnly = true)
    public List<Notification> getAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Notification> getByRecipient(String recipientId) {
        return repository.findByRecipientIdOrderByCreatedAtDesc(recipientId);
    }

    @Transactional(readOnly = true)
    public List<Notification> getByRecipientAndStatus(String recipientId, String status) {
        NotificationStatus notificationStatus = parseStatus(status);
        return repository.findByRecipientIdAndStatusOrderByCreatedAtDesc(recipientId, notificationStatus);
    }

    @Transactional
    public Notification markAsRead(UUID id) {
        Notification notification = get(id);
        if (notification.getStatus() == NotificationStatus.READ) {
            return notification; // idempotent
        }
        notification.setStatus(NotificationStatus.READ);
        notification.setReadAt(OffsetDateTime.now());
        return repository.save(notification);
    }

    @Transactional
    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("Notification not found");
        }
        repository.deleteById(id);
    }

    private NotificationStatus parseStatus(String status) {
        try {
            return NotificationStatus.valueOf(status.toUpperCase());
        } catch (Exception ex) {
            throw new IllegalArgumentException("Unknown status: " + status);
        }
    }
}

