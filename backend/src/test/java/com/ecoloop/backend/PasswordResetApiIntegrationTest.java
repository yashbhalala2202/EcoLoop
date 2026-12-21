package com.ecoloop.backend;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.HexFormat;

import com.ecoloop.backend.entity.PasswordResetToken;
import com.ecoloop.backend.repository.PasswordResetTokenRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
class PasswordResetApiIntegrationTest {

    private static final Pattern RESET_LINK_PATTERN =
            Pattern.compile("http://localhost:5173/reset-password\\?token=([A-Za-z0-9_-]+)");
    private static final AtomicLong NEXT_PHONE = new AtomicLong(1_200_000_000L);

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Test
    void resetTokenExpiresAfterFifteenMinutesAndCannotBeReused(CapturedOutput output) {
        String email = uniqueEmail();
        register(email);

        ResponseEntity<Map> forgotPassword = restTemplate.postForEntity(
                "/api/v1/auth/forgot-password",
                Map.of("email", email),
                Map.class
        );
        assertThat(forgotPassword.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(forgotPassword.getBody().get("message"))
                .isEqualTo("If the account exists, password reset instructions will be provided.");

        String rawToken = resetTokenFrom(output);
        PasswordResetToken storedToken = passwordResetTokenRepository
                .findByTokenHash(sha256Hex(rawToken))
                .orElseThrow();
        assertThat(storedToken.getTokenHash()).isNotEqualTo(rawToken);
        Duration remaining = Duration.between(Instant.now(), storedToken.getExpiresAt());
        assertThat(remaining).isBetween(Duration.ofMinutes(14), Duration.ofMinutes(15));

        Map<String, String> resetRequest = Map.of(
                "token", rawToken,
                "newPassword", "NewStrongPass456!"
        );
        ResponseEntity<Void> reset = restTemplate.postForEntity(
                "/api/v1/auth/reset-password",
                resetRequest,
                Void.class
        );
        assertThat(reset.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(reset.getHeaders().getFirst(HttpHeaders.SET_COOKIE))
                .contains("HttpOnly", "SameSite=Strict", "Path=/api/v1/auth", "Max-Age=0");

        ResponseEntity<Map> replay = restTemplate.postForEntity(
                "/api/v1/auth/reset-password",
                resetRequest,
                Map.class
        );
        assertThat(replay.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(login(email, "StrongPass123!").getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(login(email, "NewStrongPass456!").getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void expiredResetTokenIsRejected(CapturedOutput output) {
        String email = uniqueEmail();
        register(email);
        restTemplate.postForEntity(
                "/api/v1/auth/forgot-password",
                Map.of("email", email),
                Map.class
        );

        PasswordResetToken token = passwordResetTokenRepository
                .findByTokenHash(sha256Hex(resetTokenFrom(output)))
                .orElseThrow();
        token.setExpiresAt(Instant.now().minusSeconds(1));
        passwordResetTokenRepository.saveAndFlush(token);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/v1/auth/reset-password",
                Map.of("token", resetTokenFrom(output), "newPassword", "NewStrongPass456!"),
                Map.class
        );
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void changePasswordRequiresAuthenticationAndTheCurrentPassword() {
        String email = uniqueEmail();
        ResponseEntity<Map> registered = register(email);
        String accessToken = (String) registered.getBody().get("accessToken");

        ResponseEntity<Map> unauthenticated = restTemplate.exchange(
                "/api/v1/users/me/password",
                HttpMethod.PUT,
                new HttpEntity<>(Map.of(
                        "currentPassword", "StrongPass123!",
                        "newPassword", "NewStrongPass456!"
                )),
                Map.class
        );
        assertThat(unauthenticated.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        ResponseEntity<Map> wrongCurrentPassword = restTemplate.exchange(
                "/api/v1/users/me/password",
                HttpMethod.PUT,
                new HttpEntity<>(Map.of(
                        "currentPassword", "WrongPass123!",
                        "newPassword", "NewStrongPass456!"
                ), headers),
                Map.class
        );
        assertThat(wrongCurrentPassword.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);

        ResponseEntity<Void> changed = restTemplate.exchange(
                "/api/v1/users/me/password",
                HttpMethod.PUT,
                new HttpEntity<>(Map.of(
                        "currentPassword", "StrongPass123!",
                        "newPassword", "NewStrongPass456!"
                ), headers),
                Void.class
        );
        assertThat(changed.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(changed.getHeaders().getFirst(HttpHeaders.SET_COOKIE))
                .contains("HttpOnly", "SameSite=Strict", "Path=/api/v1/auth", "Max-Age=0");
        assertThat(login(email, "StrongPass123!").getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(login(email, "NewStrongPass456!").getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void forgotPasswordResponseDoesNotRevealUnknownAccounts(CapturedOutput output) {
        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/v1/auth/forgot-password",
                Map.of("email", uniqueEmail()),
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(response.getBody().get("message"))
                .isEqualTo("If the account exists, password reset instructions will be provided.");
        assertThat(output.getOut() + output.getErr()).doesNotContain("Development password reset link:");
    }

    private ResponseEntity<Map> register(String email) {
        return restTemplate.postForEntity(
                "/api/v1/auth/register",
                Map.of(
                        "fullName", "Password Reset Test User",
                        "email", email,
                        "phone", Long.toString(NEXT_PHONE.incrementAndGet()),
                        "password", "StrongPass123!",
                        "role", "CITIZEN"
                ),
                Map.class
        );
    }

    private ResponseEntity<Map> login(String email, String password) {
        return restTemplate.postForEntity(
                "/api/v1/auth/login",
                Map.of("email", email, "password", password),
                Map.class
        );
    }

    private String uniqueEmail() {
        return "password-reset-" + UUID.randomUUID() + "@example.test";
    }

    private String resetTokenFrom(CapturedOutput output) {
        Matcher matcher = RESET_LINK_PATTERN.matcher(output.getOut() + output.getErr());
        assertThat(matcher.find()).as("development reset link should be logged").isTrue();
        return matcher.group(1);
    }

    private String sha256Hex(String rawToken) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(rawToken.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
