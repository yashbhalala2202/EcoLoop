package com.ecoloop.backend.exception;

public class InvalidReportStatusException extends RuntimeException {

    public InvalidReportStatusException(String status) {
        super("Unsupported report status: " + status);
    }
}
