package com.ecoloop.backend.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

import com.ecoloop.backend.dto.ChangePasswordRequest;
import com.ecoloop.backend.dto.ForgotPasswordRequest;
import com.ecoloop.backend.dto.ResetPasswordRequest;
import com.ecoloop.backend.entity.PasswordResetToken;
import com.ecoloop.backend.entity.UserProfile;
import com.ecoloop.backend.exception.InvalidCredentialsException;
import com.ecoloop.backend.exception.InvalidPasswordResetTokenException;
import com.ecoloop.backend.exception.UserProfileNotFoundException;
import com.ecoloop.backend.repository.PasswordResetTokenRepository;
import com.ecoloop.backend.repository.RefreshTokenRepository;
import com.ecoloop.backend.repository.UserProfileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class PasswordResetService {

    private static final Duration RESET_TOKEN_TTL = Duration.ofMinutes(15);

    private final UserProfileRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetLinkDeliveryService deliveryService;
    private final String frontendUrl;
    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordResetService(
            UserProfileRepository userRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            PasswordResetLinkDeliveryService deliveryService,
            @Value("${app.auth.password-reset.frontend-url:http://localhost:5173}") String frontendUrl
    ) {
        this.userRepository = userRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.deliveryService = deliveryService;
        this.frontendUrl = frontendUrl;
    }

    @Transactional
    public void requestPasswordReset(ForgotPasswordRequest request) {
        deliveryService.ensureAvailable();
        userRepository.findByEmailIgnoreCaseForUpdate(request.email().trim()).ifPresent(user -> {
            passwordResetTokenRepository.deleteByUserId(user.getId());

            String rawToken = generateToken();
            PasswordResetToken token = new PasswordResetToken();
            token.setUserId(user.getId());
            token.setTokenHash(TokenHasher.sha256Hex(rawToken));
            token.setExpiresAt(Instant.now().plus(RESET_TOKEN_TTL));
            passwordResetTokenRepository.save(token);

            String resetLink = UriComponentsBuilder.fromUriString(frontendUrl)
                    .path("/reset-password")
                    .queryParam("token", rawToken)
                    .build()
                    .encode()
                    .toUriString();
            deliveryService.deliver(resetLink);
        });
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        Instant now = Instant.now();
        PasswordResetToken token = passwordResetTokenRepository
                .findByTokenHashForUpdate(TokenHasher.sha256Hex(request.token()))
                .filter(candidate -> candidate.getUsedAt() == null && candidate.getExpiresAt().isAfter(now))
                .orElseThrow(InvalidPasswordResetTokenException::new);

        UserProfile user = userRepository.findById(token.getUserId())
                .orElseThrow(InvalidPasswordResetTokenException::new);
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        token.setUsedAt(now);
        passwordResetTokenRepository.save(token);
        refreshTokenRepository.revokeActiveTokensForUserId(user.getId(), now);
    }

    @Transactional
    public void changePassword(
            String authenticatedEmail,
            ChangePasswordRequest request
    ) {
        UserProfile user = userRepository.findByEmailIgnoreCase(authenticatedEmail)
                .orElseThrow(UserProfileNotFoundException::new);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        refreshTokenRepository.revokeActiveTokensForUserId(user.getId(), Instant.now());
    }

    private String generateToken() {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }
}
