package org.example.notification_service.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateNotificationRequest(
        @NotBlank String recipientId,
        @NotBlank @Size(max = 100) String type,
        @NotBlank @Size(max = 500) String title,
        @NotBlank @Size(max = 2000) String message,
        @Size(max = 100) String relatedTransactionId
) {}

