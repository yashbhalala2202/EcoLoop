package com.ecoloop.backend.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecoloop.backend.dto.HealthResponse;
import org.junit.jupiter.api.Test;

class HealthServiceTest {

    private final HealthService healthService = new HealthService();

    @Test
    void getHealthReturnsUpStatusAndTimestamp() {
        HealthResponse response = healthService.getHealth();

        assertThat(response.status()).isEqualTo("UP");
        assertThat(response.timestamp()).isNotNull();
    }
}
