package com.ecoloop.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CancelWasteReportRequest(
        @NotBlank
        @Size(max = 500)
        String reason
) {
}
