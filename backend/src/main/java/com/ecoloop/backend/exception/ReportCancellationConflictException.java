package com.ecoloop.backend.exception;

public class ReportCancellationConflictException extends RuntimeException {

    public ReportCancellationConflictException(String status) {
        super("A report cannot be cancelled when its status is " + status
                + ". Only SUBMITTED, AI_PROCESSED, or OPEN reports can be cancelled.");
    }
}
