package com.ecoloop.backend.exception;

public class CloudinaryOperationException extends RuntimeException {

    public CloudinaryOperationException(String message, Throwable cause) {
        super(message, cause);
    }

    public CloudinaryOperationException(String message) {
        super(message);
    }
}
