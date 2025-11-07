package org.example.notification_service.api.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        String recipientId,
        String type,
        String title,
        String message,
        String status,
        OffsetDateTime createdAt,
        OffsetDateTime readAt,
        String relatedTransactionId
) {}

