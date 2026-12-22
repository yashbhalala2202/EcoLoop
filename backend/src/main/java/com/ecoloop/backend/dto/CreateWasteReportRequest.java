package com.ecoloop.backend.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.UniqueElements;

public record CreateWasteReportRequest(
        @NotEmpty
        @Size(min = 1, max = 5)
        @UniqueElements
        List<@Valid @NotNull ReportImageRequest> images,
        @NotNull
        @DecimalMin("-90.0")
        @DecimalMax("90.0")
        BigDecimal latitude,
        @NotNull
        @DecimalMin("-180.0")
        @DecimalMax("180.0")
        BigDecimal longitude,
        @Size(max = 500)
        String address,
        @Size(max = 2000)
        String description
) {
}
