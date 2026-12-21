package com.ecoloop.backend.exception;

public class InvalidRefreshTokenException extends RuntimeException {

    public InvalidRefreshTokenException() {
        super("The refresh session is invalid or has expired. Please sign in again.");
    }
}
