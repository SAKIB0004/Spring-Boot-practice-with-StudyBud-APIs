
package com.studybud.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class DjangoPasswordEncoder implements PasswordEncoder {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 22;

    private static final String SALT_CHARACTERS =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private static final String DJANGO_ALGORITHM = "pbkdf2_sha256";

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final int iterations;

    public DjangoPasswordEncoder(
            @Value("${django.password.iterations:1500000}")
            int iterations
    ) {
        this.iterations = iterations;

        if (iterations <= 0) {
            throw new IllegalArgumentException(
                    "Password iterations must be positive."
            );
        }
    }

    @Override
    public String encode(CharSequence rawPassword) {

        if (rawPassword == null) {
            throw new IllegalArgumentException("Password cannot be null.");
        }

        String salt = generateSalt();

        byte[] hash = generateHash(
                rawPassword,
                salt,
                iterations
        );

        String encodedHash = Base64.getEncoder()
                .encodeToString(hash);

        return DJANGO_ALGORITHM
                + "$" + iterations
                + "$" + salt
                + "$" + encodedHash;
    }

    @Override
    public boolean matches(
            CharSequence rawPassword,
            String encodedPassword
    ) {

        if (rawPassword == null || encodedPassword == null) {
            return false;
        }

        try {
            String[] parts = encodedPassword.split("\\$", -1);

            if (parts.length != 4 ||
                    !parts[0].equals(DJANGO_ALGORITHM)) {
                return false;
            }

            int storedIterations = Integer.parseInt(parts[1]);

            if (storedIterations <= 0 ||
                    storedIterations > 10_000_000 ||
                    parts[2].isEmpty()) {
                return false;
            }

            byte[] expectedHash = Base64.getDecoder()
                    .decode(parts[3]);

            if (expectedHash.length != 32) {
                return false;
            }

            byte[] actualHash = generateHash(
                    rawPassword,
                    parts[2],
                    storedIterations
            );

            return MessageDigest.isEqual(
                    expectedHash,
                    actualHash
            );

        } catch (Exception exception) {
            return false;
        }
    }

    private String generateSalt() {

        StringBuilder salt = new StringBuilder(SALT_LENGTH);

        for (int i = 0; i < SALT_LENGTH; i++) {
            int index = SECURE_RANDOM.nextInt(
                    SALT_CHARACTERS.length()
            );

            salt.append(SALT_CHARACTERS.charAt(index));
        }

        return salt.toString();
    }

    private byte[] generateHash(
            CharSequence rawPassword,
            String salt,
            int iterations
    ) {

        PBEKeySpec spec = new PBEKeySpec(
                rawPassword.toString().toCharArray(),
                salt.getBytes(StandardCharsets.UTF_8),
                iterations,
                KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(ALGORITHM);

            return factory.generateSecret(spec).getEncoded();

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Could not generate Django-compatible password hash.",
                    exception
            );

        } finally {
            spec.clearPassword();
        }
    }
}
