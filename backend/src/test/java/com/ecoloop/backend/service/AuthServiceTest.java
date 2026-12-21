package com.ecoloop.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import com.ecoloop.backend.dto.LoginRequest;
import com.ecoloop.backend.dto.RegistrationRequest;
import com.ecoloop.backend.dto.RegistrationRole;
import com.ecoloop.backend.entity.RefreshToken;
import com.ecoloop.backend.entity.UserProfile;
import com.ecoloop.backend.exception.AccountAlreadyExistsException;
import com.ecoloop.backend.exception.InvalidCredentialsException;
import com.ecoloop.backend.exception.InvalidRefreshTokenException;
import com.ecoloop.backend.repository.RefreshTokenRepository;
import com.ecoloop.backend.repository.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String TEST_SECRET =
            "ZWNvbG9vcC10ZXN0LXNlY3JldC1rZXktZm9yLWp3dC1zaWduaW5nLTAxMjM0NTY=";

    @Mock
    private UserProfileRepository userRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
                userRepository,
                refreshTokenRepository,
                new BCryptPasswordEncoder(),
                new JwtService(TEST_SECRET, java.time.Duration.ofMinutes(15)),
                java.time.Duration.ofDays(7)
        );
    }

    @Test
    void registerStoresOnlyEncodedPasswordAndReturnsAccessToken() {
        when(userRepository.existsByEmailIgnoreCase("vihan@example.test")).thenReturn(false);
        when(userRepository.existsByPhone("9876543210")).thenReturn(false);
        when(userRepository.saveAndFlush(any(UserProfile.class))).thenAnswer(invocation -> {
            UserProfile user = invocation.getArgument(0);
            user.setId(11L);
            return user;
        });

        AuthService.AuthSession session = authService.register(new RegistrationRequest(
                " Vihan Badeliya ",
                "vihan@example.test",
                "9876543210",
                "StrongPass123!",
                RegistrationRole.CITIZEN
        ));

        ArgumentCaptor<UserProfile> userCaptor = ArgumentCaptor.forClass(UserProfile.class);
        verify(userRepository).saveAndFlush(userCaptor.capture());
        assertThat(userCaptor.getValue().getFullName()).isEqualTo("Vihan Badeliya");
        assertThat(userCaptor.getValue().getPasswordHash()).isNotEqualTo("StrongPass123!");
        assertThat(new BCryptPasswordEncoder().matches(
                "StrongPass123!",
                userCaptor.getValue().getPasswordHash()
        )).isTrue();
        assertThat(session.response().accessToken()).isNotBlank();
        assertThat(session.response().user().role()).isEqualTo("CITIZEN");
        assertThat(session.refreshToken()).isNotBlank();
    }

    @Test
    void registerRejectsDuplicateEmailOrPhone() {
        when(userRepository.existsByEmailIgnoreCase("vihan@example.test")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(new RegistrationRequest(
                "Vihan",
                "vihan@example.test",
                "9876543210",
                "StrongPass123!",
                RegistrationRole.CITIZEN
        ))).isInstanceOf(AccountAlreadyExistsException.class);
        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void loginUsesGenericErrorForUnknownEmail() {
        when(userRepository.findByEmailIgnoreCase("missing@example.test")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest(
                "missing@example.test",
                "StrongPass123!"
        ))).isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void refreshRejectsExpiredOrRevokedTokens() {
        RefreshToken expired = new RefreshToken();
        expired.setExpiresAt(Instant.now().minusSeconds(1));
        expired.setTokenHash("not-used-by-this-test");
        when(refreshTokenRepository.findByTokenHashForUpdate(any())).thenReturn(Optional.of(expired));

        assertThatThrownBy(() -> authService.refresh("raw-refresh-token"))
                .isInstanceOf(InvalidRefreshTokenException.class);
    }
}
