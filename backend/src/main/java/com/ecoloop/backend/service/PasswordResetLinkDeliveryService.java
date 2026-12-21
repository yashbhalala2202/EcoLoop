package com.ecoloop.backend.service;

import java.util.Arrays;
import java.util.Set;

import com.ecoloop.backend.exception.PasswordResetDeliveryUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

@Service
public class PasswordResetLinkDeliveryService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PasswordResetLinkDeliveryService.class);
    private static final Set<String> DEVELOPMENT_PROFILES = Set.of("local", "dev", "test");

    private final Environment environment;

    public PasswordResetLinkDeliveryService(Environment environment) {
        this.environment = environment;
    }

    public void ensureAvailable() {
        if (!isDevelopmentProfile()) {
            throw new PasswordResetDeliveryUnavailableException();
        }
    }

    public void deliver(String resetLink) {
        ensureAvailable();
        LOGGER.info("Development password reset link: {}", resetLink);
    }

    private boolean isDevelopmentProfile() {
        return Arrays.stream(environment.getActiveProfiles()).anyMatch(DEVELOPMENT_PROFILES::contains)
                || Arrays.stream(environment.getDefaultProfiles()).anyMatch(DEVELOPMENT_PROFILES::contains);
    }
}
