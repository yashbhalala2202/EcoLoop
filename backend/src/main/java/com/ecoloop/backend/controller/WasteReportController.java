package com.ecoloop.backend.controller;

import com.ecoloop.backend.dto.CreateWasteReportRequest;
import com.ecoloop.backend.dto.CancelWasteReportRequest;
import com.ecoloop.backend.dto.MyWasteReportResponse;
import com.ecoloop.backend.dto.PagedResponse;
import com.ecoloop.backend.dto.WasteReportDetailResponse;
import com.ecoloop.backend.dto.WasteReportResponse;
import com.ecoloop.backend.service.WasteReportService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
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

    @GetMapping("/my")
    @PreAuthorize("hasRole('CITIZEN')")
    public PagedResponse<MyWasteReportResponse> getMyReports(
            Authentication authentication,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") @Min(0) @Max(100000) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        return wasteReportService.getMyReports(authentication.getName(), status, page, size);
    }

    @GetMapping("/{reportId}")
    @PreAuthorize("hasRole('CITIZEN')")
    public WasteReportDetailResponse getReportDetails(
            Authentication authentication,
            @PathVariable @Positive Long reportId
    ) {
        return wasteReportService.getReportDetails(authentication.getName(), reportId);
    }

    @PutMapping("/{reportId}/cancel")
    @PreAuthorize("hasRole('CITIZEN')")
    public WasteReportDetailResponse cancelReport(
            Authentication authentication,
            @PathVariable @Positive Long reportId,
            @Valid @RequestBody CancelWasteReportRequest request
    ) {
        return wasteReportService.cancelReport(authentication.getName(), reportId, request);
    }
}
