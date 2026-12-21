package com.ecoloop.backend.exception;

public class PasswordResetDeliveryUnavailableException extends RuntimeException {

    public PasswordResetDeliveryUnavailableException() {
        super("Password reset delivery is unavailable outside local development until email delivery is configured.");
    }
}
