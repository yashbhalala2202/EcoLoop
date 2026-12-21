package com.ecoloop.backend.exception;

public class AccountAlreadyExistsException extends RuntimeException {

    public AccountAlreadyExistsException() {
        super("An account with this email or phone already exists.");
    }
}
