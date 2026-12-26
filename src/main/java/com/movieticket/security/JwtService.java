package com.movieticket.security;

import com.movieticket.entity.Role;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.enterprise.context.ApplicationScoped;

import javax.crypto.SecretKey;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@ApplicationScoped
public class JwtService {
    public static final long LIFETIME_SECONDS = 900;
    private final SecretKey key;
    private final Clock clock;
    private final ConcurrentMap<String, Instant> revoked = new ConcurrentHashMap<>();

    public JwtService() {
        this(readEnvironmentKey(), Clock.systemUTC());
    }

    JwtService(SecretKey key, Clock clock) {
        this.key = key;
        this.clock = clock;
    }

    private static SecretKey readEnvironmentKey() {
        String encoded = System.getenv("CINEMA_JWT_SECRET");
        if (encoded == null || encoded.isBlank()) {
            throw new IllegalStateException("CINEMA_JWT_SECRET must be set before API token login.");
        }
        try {
            return Keys.hmacShaKeyFor(Decoders.BASE64.decode(encoded));
        } catch (RuntimeException e) {
            throw new IllegalStateException("CINEMA_JWT_SECRET must be Base64 for at least 32 random bytes.", e);
        }
    }

    public String issue(Long userId, String username, Role role) {
        Instant now = clock.instant();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .id(UUID.randomUUID().toString())
                .claim("username", username)
                .claim("role", role.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(Duration.ofSeconds(LIFETIME_SECONDS))))
                .signWith(key)
                .compact();
    }

    public Optional<JwtIdentity> verify(String token) {
        try {
            var claims = Jwts.parser().verifyWith(key).clock(() -> Date.from(clock.instant()))
                    .build().parseSignedClaims(token).getPayload();
            String tokenId = claims.getId();
            Instant expires = claims.getExpiration().toInstant();
            Instant now = clock.instant();
            revoked.entrySet().removeIf(entry -> !entry.getValue().isAfter(now));
            if (tokenId == null || revoked.containsKey(tokenId)) return Optional.empty();
            String subject = claims.getSubject();
            Object username = claims.get("username");
            Object role = claims.get("role");
            if (subject == null || username == null || role == null) return Optional.empty();
            return Optional.of(new JwtIdentity(Long.valueOf(subject),
                    username.toString(), Role.valueOf(role.toString())));
        } catch (JwtException | IllegalArgumentException | NullPointerException e) {
            return Optional.empty();
        }
    }

    public void revoke(String token) {
        try {
            var claims = Jwts.parser().verifyWith(key).clock(() -> Date.from(clock.instant()))
                    .build().parseSignedClaims(token).getPayload();
            if (claims.getId() != null) revoked.put(claims.getId(), claims.getExpiration().toInstant());
        } catch (JwtException | IllegalArgumentException | NullPointerException ignored) {
            // Malformed or expired tokens are already unusable.
        }
    }

    public static String bearerToken(String authorization) {
        if (authorization == null || !authorization.regionMatches(true, 0, "Bearer ", 0, 7)) return null;
        String token = authorization.substring(7).trim();
        return token.isEmpty() ? null : token;
    }
}
