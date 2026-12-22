package com.ecoloop.backend.controller;

import com.ecoloop.backend.dto.CreateWasteReportRequest;
import com.ecoloop.backend.dto.WasteReportResponse;
import com.ecoloop.backend.service.WasteReportService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reports")
public class WasteReportController {

    private final WasteReportService wasteReportService;

    public WasteReportController(WasteReportService wasteReportService) {
        this.wasteReportService = wasteReportService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CITIZEN')")
    public WasteReportResponse createReport(
            Authentication authentication,
            @Valid @RequestBody CreateWasteReportRequest request
    ) {
        return wasteReportService.createReport(authentication.getName(), request);
    }
}
