package com.ecoloop.backend.controller;

import com.ecoloop.backend.dto.UpdateUserProfileRequest;
import com.ecoloop.backend.dto.UserProfileResponse;
import com.ecoloop.backend.service.UserProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users/me")
public class UserProfileController {

    private final UserProfileService userProfileService;

    public UserProfileController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CITIZEN', 'COLLECTOR', 'ADMIN')")
    public UserProfileResponse getMyProfile(Authentication authentication) {
        return userProfileService.getMyProfile(authentication.getName());
    }

    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAnyRole('CITIZEN', 'COLLECTOR', 'ADMIN')")
    public UserProfileResponse updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateUserProfileRequest request
    ) {
        return userProfileService.updateMyProfile(authentication.getName(), request);
    }
}
