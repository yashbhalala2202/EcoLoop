package com.ecoloop.backend.exception;

public class ReportDailyLimitExceededException extends RuntimeException {

    public ReportDailyLimitExceededException() {
        super("You can submit up to 10 waste reports per day.");
    }
}
