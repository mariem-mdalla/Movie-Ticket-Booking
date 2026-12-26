package com.movieticket.security;

import com.movieticket.entity.Role;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import javax.crypto.SecretKey;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    private static final class AdjustableClock extends Clock {
        private final AtomicReference<Instant> now = new AtomicReference<>(Instant.parse("2030-01-01T00:00:00Z"));
        @Override public ZoneId getZone() { return ZoneId.of("UTC"); }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return now.get(); }
    }

    @Test void validatesClaimsAndRevokesLoggedOutToken() {
        SecretKey key = Keys.hmacShaKeyFor(new byte[32]);
        AdjustableClock clock = new AdjustableClock();
        JwtService service = new JwtService(key, clock);
        String token = service.issue(42L, "mariem", Role.CUSTOMER);
        JwtIdentity identity = service.verify(token).orElseThrow();
        assertEquals(42L, identity.userId());
        assertEquals("mariem", identity.username());
        assertEquals(Role.CUSTOMER, identity.role());
        service.revoke(token);
        assertTrue(service.verify(token).isEmpty());
    }

    @Test void rejectsExpiredToken() {
        SecretKey key = Keys.hmacShaKeyFor(new byte[32]);
        AdjustableClock clock = new AdjustableClock();
        JwtService service = new JwtService(key, clock);
        String token = service.issue(42L, "mariem", Role.CUSTOMER);
        clock.now.set(Instant.parse("2030-01-01T00:16:00Z"));
        assertTrue(service.verify(token).isEmpty());
    }
}
