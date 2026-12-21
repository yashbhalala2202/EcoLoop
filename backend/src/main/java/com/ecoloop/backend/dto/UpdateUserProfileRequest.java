package com.ecoloop.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateUserProfileRequest(
        @NotBlank
        @Size(max = 120)
        String fullName,

        @Pattern(regexp = "^$|^\\+?[1-9]\\d{7,14}$")
        String phone,

        @Size(max = 500)
        String address,

        @Size(max = 100)
        String city,

        @Size(max = 2048)
        @Pattern(regexp = "^$|^https?://\\S+$")
        String avatarUrl
) {
}
