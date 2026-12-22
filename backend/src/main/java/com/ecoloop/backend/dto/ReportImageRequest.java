package com.ecoloop.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record ReportImageRequest(
        @NotBlank
        @URL(protocol = "https")
        @Size(max = 2048)
        String secureUrl,
        @NotBlank
        @Size(max = 255)
        String publicId
) {
}
