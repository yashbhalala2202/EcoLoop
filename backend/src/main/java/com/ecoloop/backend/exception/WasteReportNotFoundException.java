package com.ecoloop.backend.exception;

public class WasteReportNotFoundException extends RuntimeException {

    public WasteReportNotFoundException() {
        super("Waste report was not found.");
    }
}
