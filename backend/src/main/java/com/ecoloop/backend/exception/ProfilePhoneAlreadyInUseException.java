package com.ecoloop.backend.exception;

public class ProfilePhoneAlreadyInUseException extends RuntimeException {

    public ProfilePhoneAlreadyInUseException() {
        super("This phone number is already in use.");
    }
}
