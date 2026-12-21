package com.ecoloop.backend.dto;

public record UserProfileResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        String address,
        String city,
        String avatarUrl
) {
}
