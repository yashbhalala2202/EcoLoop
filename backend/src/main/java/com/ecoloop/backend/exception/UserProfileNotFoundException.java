package com.ecoloop.backend.exception;

public class UserProfileNotFoundException extends RuntimeException {

    public UserProfileNotFoundException() {
        super("The authenticated user's profile was not found.");
    }
}
