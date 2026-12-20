package com.ecoloop.backend.dto;

import java.time.Instant;

public record HealthResponse(String status, Instant timestamp) {
}
