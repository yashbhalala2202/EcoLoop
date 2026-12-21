package com.ecoloop.backend.controller;

import com.ecoloop.backend.dto.ChangePasswordRequest;
import com.ecoloop.backend.dto.UpdateUserProfileRequest;
import com.ecoloop.backend.dto.UserProfileResponse;
import com.ecoloop.backend.service.PasswordResetService;
import com.ecoloop.backend.service.UserProfileService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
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
    private final PasswordResetService passwordResetService;
    private final boolean secureCookie;

    public UserProfileController(
            UserProfileService userProfileService,
            PasswordResetService passwordResetService,
            @Value("${AUTH_COOKIE_SECURE:false}") boolean secureCookie
    ) {
        this.userProfileService = userProfileService;
        this.passwordResetService = passwordResetService;
        this.secureCookie = secureCookie;
    }

    @GetMapping
    public UserProfileResponse getMyProfile(Authentication authentication) {
        return userProfileService.getMyProfile(authentication.getName());
    }

    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    public UserProfileResponse updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateUserProfileRequest request
    ) {
        return userProfileService.updateMyProfile(authentication.getName(), request);
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeMyPassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request,
            HttpServletResponse response
    ) {
        passwordResetService.changePassword(authentication.getName(), request);
        response.addHeader(
                HttpHeaders.SET_COOKIE,
                ResponseCookie.from("ecoloop_refresh", "")
                        .httpOnly(true)
                        .secure(secureCookie)
                        .sameSite("Strict")
                        .path("/api/v1/auth")
                        .maxAge(0)
                        .build()
                        .toString()
        );
    }
}
