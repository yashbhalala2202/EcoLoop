package com.ecoloop.backend.service;

import java.time.Instant;

import com.ecoloop.backend.dto.HealthResponse;
import org.springframework.stereotype.Service;

@Service
public class HealthService {

    public HealthResponse getHealth() {
        return new HealthResponse("UP", Instant.now());
    }
}
