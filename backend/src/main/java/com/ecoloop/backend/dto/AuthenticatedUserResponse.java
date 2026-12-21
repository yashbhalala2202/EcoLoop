package com.ecoloop.backend.dto;

public record AuthenticatedUserResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        String role
) {
}
