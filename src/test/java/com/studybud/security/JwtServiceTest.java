
package com.studybud.security;

import com.studybud.config.JwtConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        byte[] secret = new byte[32];

        for (int i = 0; i < secret.length; i++) {
            secret[i] = (byte) (i + 1);
        }

        SecretKey key = io.jsonwebtoken.security.Keys.hmacShaKeyFor(secret);

        jwtService = new JwtService(key, 1800000, 1800000);
    }

    @Test
    void shouldGenerateValidAccessToken() {
        String token = jwtService.generateAccessToken("test@example.com");

        assertNotNull(token);
        assertTrue(jwtService.isTokenValid(token));
        assertTrue(jwtService.isAccessToken(token));
        assertFalse(jwtService.isRefreshToken(token));
    }

    @Test
    void shouldGenerateValidRefreshToken() {
        String token = jwtService.generateRefreshToken("test@example.com");

        assertNotNull(token);
        assertTrue(jwtService.isTokenValid(token));
        assertTrue(jwtService.isRefreshToken(token));
        assertFalse(jwtService.isAccessToken(token));
    }

    @Test
    void shouldExtractEmailFromToken() {
        String token = jwtService.generateAccessToken("test@example.com");

        assertEquals("test@example.com", jwtService.extractEmail(token));
    }

    @Test
    void shouldRejectInvalidToken() {
        assertFalse(jwtService.isTokenValid("invalid.jwt.token"));
    }

    @Test
    void shouldRejectExpiredToken() {
        JwtService expiredJwtService = new JwtService(
                getTestKey(),
                -1000,
                -1000
        );

        String token = expiredJwtService.generateAccessToken("test@example.com");

        assertFalse(expiredJwtService.isTokenValid(token));
    }

    private SecretKey getTestKey() {
        byte[] secret = new byte[32];

        for (int i = 0; i < secret.length; i++) {
            secret[i] = (byte) (i + 1);
        }

        return io.jsonwebtoken.security.Keys.hmacShaKeyFor(secret);
    }
}
