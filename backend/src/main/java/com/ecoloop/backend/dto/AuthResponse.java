package com.ecoloop.backend.dto;

public record AuthResponse(
        String accessToken,
        String tokenType,
        AuthenticatedUserResponse user
) {
}
