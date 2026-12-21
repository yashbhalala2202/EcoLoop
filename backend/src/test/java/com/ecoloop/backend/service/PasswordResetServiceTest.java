package com.ecoloop.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.ecoloop.backend.dto.ChangePasswordRequest;
import com.ecoloop.backend.dto.ForgotPasswordRequest;
import com.ecoloop.backend.dto.ResetPasswordRequest;
import com.ecoloop.backend.entity.PasswordResetToken;
import com.ecoloop.backend.entity.UserProfile;
import com.ecoloop.backend.exception.InvalidCredentialsException;
import com.ecoloop.backend.exception.InvalidPasswordResetTokenException;
import com.ecoloop.backend.repository.PasswordResetTokenRepository;
import com.ecoloop.backend.repository.RefreshTokenRepository;
import com.ecoloop.backend.repository.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class PasswordResetServiceTest {

    private static final Pattern RESET_LINK_PATTERN =
            Pattern.compile("http://localhost:5173/reset-password\\?token=([A-Za-z0-9_-]+)");

    @Mock
    private UserProfileRepository userRepository;

    @Mock
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private PasswordResetLinkDeliveryService deliveryService;

    private PasswordEncoder passwordEncoder;
    private PasswordResetService passwordResetService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        passwordResetService = new PasswordResetService(
                userRepository,
                passwordResetTokenRepository,
                refreshTokenRepository,
                passwordEncoder,
                deliveryService,
                "http://localhost:5173"
        );
    }

    @Test
    void resetRequestStoresOnlyATokenHashWithFifteenMinuteExpiry() {
        UserProfile user = user();
        when(userRepository.findByEmailIgnoreCaseForUpdate("person@example.test"))
                .thenReturn(Optional.of(user));

        passwordResetService.requestPasswordReset(new ForgotPasswordRequest("person@example.test"));

        ArgumentCaptor<PasswordResetToken> tokenCaptor = ArgumentCaptor.forClass(PasswordResetToken.class);
        verify(passwordResetTokenRepository).save(tokenCaptor.capture());
        ArgumentCaptor<String> linkCaptor = ArgumentCaptor.forClass(String.class);
        verify(deliveryService).deliver(linkCaptor.capture());
        Matcher matcher = RESET_LINK_PATTERN.matcher(linkCaptor.getValue());
        assertThat(matcher.find()).isTrue();
        String rawToken = matcher.group(1);
        PasswordResetToken storedToken = tokenCaptor.getValue();
        assertThat(storedToken.getTokenHash()).isEqualTo(TokenHasher.sha256Hex(rawToken));
        assertThat(storedToken.getTokenHash()).isNotEqualTo(rawToken);
        assertThat(Duration.between(Instant.now(), storedToken.getExpiresAt()))
                .isBetween(Duration.ofMinutes(14), Duration.ofMinutes(15));
        verify(deliveryService).ensureAvailable();
    }

    @Test
    void resetRequestForUnknownAccountDoesNotCreateOrDeliverAToken() {
        when(userRepository.findByEmailIgnoreCaseForUpdate("missing@example.test"))
                .thenReturn(Optional.empty());

        passwordResetService.requestPasswordReset(new ForgotPasswordRequest("missing@example.test"));

        verify(passwordResetTokenRepository, never()).save(any(PasswordResetToken.class));
        verify(deliveryService, never()).deliver(anyString());
    }

    @Test
    void expiredResetTokenIsRejectedWithoutChangingTheAccount() {
        String rawToken = "one-time-token";
        PasswordResetToken token = new PasswordResetToken();
        token.setTokenHash(TokenHasher.sha256Hex(rawToken));
        token.setUserId(7L);
        token.setExpiresAt(Instant.now().minusSeconds(1));
        when(passwordResetTokenRepository.findByTokenHashForUpdate(token.getTokenHash()))
                .thenReturn(Optional.of(token));

        assertThatThrownBy(() -> passwordResetService.resetPassword(
                new ResetPasswordRequest(rawToken, "NewStrongPass456!")
        )).isInstanceOf(InvalidPasswordResetTokenException.class);

        verify(userRepository, never()).findById(7L);
        verify(refreshTokenRepository, never()).revokeActiveTokensForUserId(eq(7L), any(Instant.class));
    }

    @Test
    void successfulResetChangesPasswordConsumesTokenAndRevokesSessions() {
        String rawToken = "one-time-token";
        PasswordResetToken token = new PasswordResetToken();
        token.setTokenHash(TokenHasher.sha256Hex(rawToken));
        token.setUserId(7L);
        token.setExpiresAt(Instant.now().plusSeconds(60));
        UserProfile user = user();
        when(passwordResetTokenRepository.findByTokenHashForUpdate(token.getTokenHash()))
                .thenReturn(Optional.of(token));
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));

        passwordResetService.resetPassword(new ResetPasswordRequest(rawToken, "NewStrongPass456!"));

        assertThat(passwordEncoder.matches("NewStrongPass456!", user.getPasswordHash())).isTrue();
        assertThat(token.getUsedAt()).isNotNull();
        verify(passwordResetTokenRepository).save(token);
        verify(refreshTokenRepository).revokeActiveTokensForUserId(eq(7L), any(Instant.class));
    }

    @Test
    void changePasswordRequiresTheCurrentPasswordAndRevokesSessions() {
        UserProfile user = user();
        user.setPasswordHash(passwordEncoder.encode("StrongPass123!"));
        when(userRepository.findByEmailIgnoreCase("person@example.test")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> passwordResetService.changePassword(
                "person@example.test",
                new ChangePasswordRequest("WrongPass123!", "NewStrongPass456!")
        )).isInstanceOf(InvalidCredentialsException.class);
        verify(userRepository, never()).save(any(UserProfile.class));
        verify(refreshTokenRepository, never()).revokeActiveTokensForUserId(eq(7L), any(Instant.class));

        passwordResetService.changePassword(
                "person@example.test",
                new ChangePasswordRequest("StrongPass123!", "NewStrongPass456!")
        );
        assertThat(passwordEncoder.matches("NewStrongPass456!", user.getPasswordHash())).isTrue();
        verify(userRepository).save(user);
        verify(refreshTokenRepository).revokeActiveTokensForUserId(eq(7L), any(Instant.class));
    }

    private UserProfile user() {
        UserProfile user = new UserProfile();
        user.setId(7L);
        user.setEmail("person@example.test");
        user.setPasswordHash(passwordEncoder.encode("StrongPass123!"));
        return user;
    }
}
