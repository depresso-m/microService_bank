package org.example.notification_service.api;

import jakarta.validation.Valid;
import org.example.notification_service.api.dto.CreateNotificationRequest;
import org.example.notification_service.api.dto.NotificationResponse;
import org.example.notification_service.domain.Notification;
import org.example.notification_service.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<NotificationResponse> create(@Valid @RequestBody CreateNotificationRequest req) {
        Notification notification = service.create(
                req.recipientId(),
                req.type(),
                req.title(),
                req.message(),
                req.relatedTransactionId()
        );
        URI location = URI.create("/api/notifications/" + notification.getId());
        return ResponseEntity.created(location).body(toResponse(notification));
    }

    @GetMapping("/{id}")
    public NotificationResponse get(@PathVariable("id") UUID id) {
        return toResponse(service.get(id));
    }

    @GetMapping
    public List<NotificationResponse> getAll(
            @RequestParam(required = false) String recipientId,
            @RequestParam(required = false) String status) {
        if (recipientId != null) {
            if (status != null) {
                return service.getByRecipientAndStatus(recipientId, status).stream()
                        .map(this::toResponse)
                        .toList();
            }
            return service.getByRecipient(recipientId).stream()
                    .map(this::toResponse)
                    .toList();
        }
        return service.getAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/read")
    public NotificationResponse markAsRead(@PathVariable("id") UUID id) {
        return toResponse(service.markAsRead(id));
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getRecipientId(),
                notification.getType(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getStatus().name(),
                notification.getCreatedAt(),
                notification.getReadAt(),
                notification.getRelatedTransactionId()
        );
    }
}

