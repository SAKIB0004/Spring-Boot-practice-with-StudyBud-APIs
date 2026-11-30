
package com.studybud.config;

import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HexFormat;

@Configuration
public class JwtConfig {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @PostConstruct
    public void verifyJwtSecret() throws Exception {
        byte[] hash = MessageDigest.getInstance("SHA-256")
                .digest(jwtSecret.getBytes(StandardCharsets.UTF_8));

        String fingerprint = HexFormat.of()
                .formatHex(hash)
                .substring(0, 12)
                .toUpperCase();

        System.out.println("JWT Secret Length: " + jwtSecret.length());
        System.out.println("JWT Secret Fingerprint: " + fingerprint);
    }

    @Bean
    public SecretKey jwtSigningKey() {
        byte[] keyBytes;

        try {
            keyBytes = Base64.getDecoder().decode(jwtSecret);
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException(
                    "JWT_SECRET must be a valid Base64-encoded secret.",
                    exception
            );
        }

        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "JWT_SECRET must contain at least 32 decoded bytes."
            );
        }

        return Keys.hmacShaKeyFor(keyBytes);
    }
}
