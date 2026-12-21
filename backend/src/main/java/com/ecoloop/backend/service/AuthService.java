package com.ecoloop.backend.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

import com.ecoloop.backend.dto.AuthResponse;
import com.ecoloop.backend.dto.AuthenticatedUserResponse;
import com.ecoloop.backend.dto.LoginRequest;
import com.ecoloop.backend.dto.RegistrationRequest;
import com.ecoloop.backend.entity.RefreshToken;
import com.ecoloop.backend.entity.UserProfile;
import com.ecoloop.backend.exception.AccountAlreadyExistsException;
import com.ecoloop.backend.exception.InvalidCredentialsException;
import com.ecoloop.backend.exception.InvalidRefreshTokenException;
import com.ecoloop.backend.repository.RefreshTokenRepository;
import com.ecoloop.backend.repository.UserProfileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserProfileRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final Duration refreshTokenTtl;
    private final String dummyPasswordHash;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(
            UserProfileRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Value("${app.auth.refresh-token-ttl:PT168H}") Duration refreshTokenTtl
    ) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenTtl = refreshTokenTtl;
        this.dummyPasswordHash = passwordEncoder.encode("not-a-real-password");
    }

    @Transactional
    public AuthSession register(RegistrationRequest request) {
        String email = request.email().trim();
        String phone = request.phone().trim();
        if (userRepository.existsByEmailIgnoreCase(email) || userRepository.existsByPhone(phone)) {
            throw new AccountAlreadyExistsException();
        }

        UserProfile user = new UserProfile();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setUserRole(request.role().name());
        user.setAccountStatus("ACTIVE");

        try {
            user = userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException exception) {
            throw new AccountAlreadyExistsException();
        }
        return createSession(user);
    }

    @Transactional
    public AuthSession login(LoginRequest request) {
        UserProfile user = userRepository.findByEmailIgnoreCase(request.email().trim()).orElse(null);
        String passwordHash = user == null ? dummyPasswordHash : user.getPasswordHash();
        boolean passwordMatches = passwordEncoder.matches(request.password(), passwordHash);
        if (user == null || !passwordMatches || !"ACTIVE".equals(user.getAccountStatus())) {
            throw new InvalidCredentialsException();
        }
        return createSession(user);
    }

    @Transactional
    public AuthSession refresh(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new InvalidRefreshTokenException();
        }

        RefreshToken oldToken = refreshTokenRepository.findByTokenHashForUpdate(hashToken(rawRefreshToken))
                .filter(token -> token.getRevokedAt() == null && token.getExpiresAt().isAfter(Instant.now()))
                .orElseThrow(InvalidRefreshTokenException::new);

        UserProfile user = userRepository.findById(oldToken.getUserId())
                .filter(candidate -> "ACTIVE".equals(candidate.getAccountStatus()))
                .orElseThrow(InvalidRefreshTokenException::new);
        oldToken.revoke(Instant.now());
        refreshTokenRepository.save(oldToken);
        return createSession(user);
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }
        refreshTokenRepository.findByTokenHashForUpdate(hashToken(rawRefreshToken))
                .filter(token -> token.getRevokedAt() == null)
                .ifPresent(token -> {
                    token.revoke(Instant.now());
                    refreshTokenRepository.save(token);
                });
    }

    private AuthSession createSession(UserProfile user) {
        byte[] randomBytes = new byte[48];
        secureRandom.nextBytes(randomBytes);
        String rawRefreshToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUserId(user.getId());
        refreshToken.setTokenHash(hashToken(rawRefreshToken));
        refreshToken.setExpiresAt(Instant.now().plus(refreshTokenTtl));
        refreshTokenRepository.save(refreshToken);

        AuthResponse response = new AuthResponse(
                jwtService.createAccessToken(user),
                "Bearer",
                toAuthenticatedUser(user)
        );
        return new AuthSession(response, rawRefreshToken);
    }

    private String hashToken(String rawToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is required by the Java runtime.", exception);
        }
    }

    private AuthenticatedUserResponse toAuthenticatedUser(UserProfile user) {
        return new AuthenticatedUserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getUserRole()
        );
    }

    public record AuthSession(AuthResponse response, String refreshToken) {
    }
}
