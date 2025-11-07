package org.example.notification_service.api.error;

import java.time.OffsetDateTime;

public record ApiError(
        String message,
        String path,
        OffsetDateTime timestamp
) {}

