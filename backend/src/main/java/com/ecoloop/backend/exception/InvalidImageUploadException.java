package com.ecoloop.backend.exception;

public class InvalidImageUploadException extends RuntimeException {

    public InvalidImageUploadException(String message) {
        super(message);
    }
}
