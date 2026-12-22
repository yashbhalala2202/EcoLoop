package com.ecoloop.backend.controller;

import java.util.List;

import com.ecoloop.backend.dto.LocationSearchResult;
import com.ecoloop.backend.dto.ReverseGeocodeResponse;
import com.ecoloop.backend.service.ReverseGeocodingService;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/v1/geo")
public class GeoController {

    private final ReverseGeocodingService reverseGeocodingService;

    public GeoController(ReverseGeocodingService reverseGeocodingService) {
        this.reverseGeocodingService = reverseGeocodingService;
    }

    @GetMapping("/reverse")
    @PreAuthorize("hasRole('CITIZEN')")
    public ReverseGeocodeResponse reverseGeocode(
            @RequestParam
            @DecimalMin("-90.0")
            @DecimalMax("90.0") double lat,
            @RequestParam
            @DecimalMin("-180.0")
            @DecimalMax("180.0") double lng
    ) {
        return new ReverseGeocodeResponse(reverseGeocodingService.reverseGeocode(lat, lng));
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('CITIZEN')")
    public List<LocationSearchResult> search(
            @RequestParam @NotBlank @Size(min = 2, max = 200) String q
    ) {
        return reverseGeocodingService.searchLocations(q);
    }
}
