package com.ecoloop.backend.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

import com.ecoloop.backend.entity.UserProfile;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final Duration accessTokenTtl;

    public JwtService(
            @Value("${JWT_SECRET}") String base64Secret,
            @Value("${app.auth.access-token-ttl:PT15M}") Duration accessTokenTtl
    ) {
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(base64Secret));
        this.accessTokenTtl = accessTokenTtl;
    }

    public String createAccessToken(UserProfile user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .issuer("ecoloop")
                .subject(user.getEmail())
                .claim("role", user.getUserRole())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(accessTokenTtl)))
                .signWith(signingKey)
                .compact();
    }

    public Optional<AuthenticatedPrincipal> parseAccessToken(String token) {
        try {
            Jws<Claims> parsed = Jwts.parser()
                    .verifyWith(signingKey)
                    .requireIssuer("ecoloop")
                    .build()
                    .parseSignedClaims(token);
            String subject = parsed.getPayload().getSubject();
            String role = parsed.getPayload().get("role", String.class);
            if (subject == null || role == null) {
                return Optional.empty();
            }
            return Optional.of(new AuthenticatedPrincipal(subject, role));
        } catch (JwtException | IllegalArgumentException exception) {
            return Optional.empty();
        }
    }

    public record AuthenticatedPrincipal(String email, String role) {
    }
}
