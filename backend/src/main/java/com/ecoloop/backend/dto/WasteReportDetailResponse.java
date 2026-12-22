package com.ecoloop.backend.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record WasteReportDetailResponse(
        Long id,
        String status,
        String wasteType,
        String severity,
        BigDecimal latitude,
        BigDecimal longitude,
        String address,
        String description,
        List<String> imageUrls,
        Instant createdAt,
        List<ReportStatusHistoryResponse> statusHistory,
        CollectorSummaryResponse assignedCollector
) {
}
