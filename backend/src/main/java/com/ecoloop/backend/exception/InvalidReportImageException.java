package com.ecoloop.backend.exception;

public class InvalidReportImageException extends RuntimeException {

    public InvalidReportImageException() {
        super("Each report photo must be an uploaded image owned by your account.");
    }
}
