package com.ecoloop.backend.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record WasteReportResponse(
        Long id,
        String status,
        BigDecimal latitude,
        BigDecimal longitude,
        String address,
        String description,
        List<String> imageUrls,
        Instant createdAt
) {
}
