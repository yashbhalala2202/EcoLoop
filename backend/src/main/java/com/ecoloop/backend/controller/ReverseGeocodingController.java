package com.ecoloop.backend.controller;

import com.ecoloop.backend.dto.ReverseGeocodeResponse;
import com.ecoloop.backend.service.ReverseGeocodingService;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/v1/locations")
public class ReverseGeocodingController {

    private final ReverseGeocodingService reverseGeocodingService;

    public ReverseGeocodingController(ReverseGeocodingService reverseGeocodingService) {
        this.reverseGeocodingService = reverseGeocodingService;
    }

    @GetMapping("/reverse-geocode")
    @PreAuthorize("hasRole('CITIZEN')")
    public ReverseGeocodeResponse reverseGeocode(
            @RequestParam
            @DecimalMin("-90.0")
            @DecimalMax("90.0") double latitude,
            @RequestParam
            @DecimalMin("-180.0")
            @DecimalMax("180.0") double longitude
    ) {
        return new ReverseGeocodeResponse(reverseGeocodingService.reverseGeocode(latitude, longitude));
    }
}
