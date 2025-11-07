package org.example.transfer_service.api.dto;

import java.time.OffsetDateTime;

public record HistoryEntryResponse(
        String fromStatus,
        String toStatus,
        String eventType,
        String note,
        OffsetDateTime occurredAt
) {}



