package com.ecoloop.backend.dto;

import java.time.Instant;
import java.util.List;

public record MyWasteReportResponse(
        Long id,
        String status,
        String address,
        String description,
        List<String> imageUrls,
        Instant createdAt
) {
}
