
package com.studybud.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Service
public class DjangoJwtService {

    private final SecretKey signingKey;

    public DjangoJwtService(
            @Value("${jwt.django-secret}") String djangoJwtSecret
    ) {
        byte[] keyBytes = djangoJwtSecret.getBytes(StandardCharsets.UTF_8);

        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "DJANGO_JWT_SECRET must contain at least 32 bytes."
            );
        }

        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isAccessToken(String token) {
        try {
            Claims claims = extractAllClaims(token);

            return "access".equals(
                    claims.get("token_type", String.class)
            );

        } catch (Exception exception) {
            return false;
        }
    }

    public Long extractUserId(String token) {
        Claims claims = extractAllClaims(token);

        Object userId = claims.get("user_id");

        if (userId == null) {
            throw new IllegalArgumentException(
                    "Django JWT does not contain user_id."
            );
        }

        if (userId instanceof Number number) {
            return number.longValue();
        }

        return Long.parseLong(userId.toString());
    }
}
