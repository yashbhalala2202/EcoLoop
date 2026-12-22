package com.ecoloop.backend.dto;

import java.time.Instant;

public record ReportStatusHistoryResponse(
        String previousStatus,
        String newStatus,
        String reason,
        Instant changedAt
) {
}
