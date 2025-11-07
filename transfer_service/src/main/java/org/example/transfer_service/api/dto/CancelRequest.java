package org.example.transfer_service.api.dto;

import jakarta.validation.constraints.Size;

public record CancelRequest(
        @Size(max = 512) String reason
) {}



