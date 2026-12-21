package com.ecoloop.backend.controller;

import java.time.Duration;

import com.ecoloop.backend.dto.AuthResponse;
import com.ecoloop.backend.dto.ForgotPasswordRequest;
import com.ecoloop.backend.dto.LoginRequest;
import com.ecoloop.backend.dto.MessageResponse;
import com.ecoloop.backend.dto.RegistrationRequest;
import com.ecoloop.backend.dto.ResetPasswordRequest;
import com.ecoloop.backend.exception.InvalidRefreshTokenException;
import com.ecoloop.backend.service.AuthService;
import com.ecoloop.backend.service.AuthService.AuthSession;
import com.ecoloop.backend.service.PasswordResetService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private static final String REFRESH_COOKIE = "ecoloop_refresh";
    private static final String COOKIE_PATH = "/api/v1/auth";

    private final AuthService authService;
    private final PasswordResetService passwordResetService;
    private final boolean secureCookie;
    private final Duration refreshTokenTtl;

    public AuthController(
            AuthService authService,
            PasswordResetService passwordResetService,
            @Value("${AUTH_COOKIE_SECURE:false}") boolean secureCookie,
            @Value("${app.auth.refresh-token-ttl:PT168H}") Duration refreshTokenTtl
    ) {
        this.authService = authService;
        this.passwordResetService = passwordResetService;
        this.secureCookie = secureCookie;
        this.refreshTokenTtl = refreshTokenTtl;
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponse> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        passwordResetService.requestPasswordReset(request);
        return ResponseEntity.accepted().body(new MessageResponse(
                "If the account exists, password reset instructions will be provided."
        ));
    }

    @PostMapping("/reset-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPassword(
            @Valid @RequestBody ResetPasswordRequest request,
            HttpServletResponse servletResponse
    ) {
        passwordResetService.resetPassword(request);
        clearRefreshCookie(servletResponse);
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegistrationRequest request,
            HttpServletResponse servletResponse
    ) {
        return createSession(authService.register(request), HttpStatus.CREATED, servletResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse servletResponse
    ) {
        return createSession(authService.login(request), HttpStatus.OK, servletResponse);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken,
            HttpServletResponse servletResponse
    ) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new InvalidRefreshTokenException();
        }
        return createSession(authService.refresh(refreshToken), HttpStatus.OK, servletResponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken,
            HttpServletResponse servletResponse
    ) {
        authService.logout(refreshToken);
        clearRefreshCookie(servletResponse);
        return ResponseEntity.noContent().build();
    }

    private void clearRefreshCookie(HttpServletResponse servletResponse) {
        servletResponse.addHeader(HttpHeaders.SET_COOKIE, refreshCookie("", 0).toString());
    }

    private ResponseEntity<AuthResponse> createSession(
            AuthSession session,
            HttpStatus status,
            HttpServletResponse servletResponse
    ) {
        servletResponse.addHeader(
                HttpHeaders.SET_COOKIE,
                refreshCookie(session.refreshToken(), refreshTokenTtl.toSeconds()).toString()
        );
        return ResponseEntity.status(status).body(session.response());
    }

    private ResponseCookie refreshCookie(String value, long maxAgeSeconds) {
        return ResponseCookie.from(REFRESH_COOKIE, value)
                .httpOnly(true)
                .secure(secureCookie)
                .sameSite("Strict")
                .path(COOKIE_PATH)
                .maxAge(maxAgeSeconds)
                .build();
    }
}
