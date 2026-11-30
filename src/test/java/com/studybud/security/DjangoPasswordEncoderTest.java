
package com.studybud.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DjangoPasswordEncoderTest {

    private final DjangoPasswordEncoder encoder =
            new DjangoPasswordEncoder(1_500_000);

    @Test
    void shouldRejectInvalidPassword() {

        String existingHash =
                "pbkdf2_sha256$1500000$gcnK1VytbqMSehIJa9A1Gn$SPse/jxBhYKt+HiQ2tgcWDAYSMwPaK9Ln/GD5zmZvMU=";

        assertFalse(
                encoder.matches("wrong-password", existingHash)
        );
    }

    @Test
    void shouldRejectInvalidHashFormat() {

        assertFalse(
                encoder.matches("password", "invalid-hash")
        );
    }

    @Test
    void shouldMatchCorrectDjangoPassword() {

        String rawPassword = "StudyBuddy-Test-2026";

        String djangoHash =
                "pbkdf2_sha256$1500000$studybud-test-salt$dip99b1fiIB0TAmsd0gPAyKjC3QESpgJdftmd8wUAAQ=";

        assertTrue(
                encoder.matches(rawPassword, djangoHash),
                "Correct password should match Django PBKDF2 hash"
        );
    }

    @Test
    void shouldEncodeDjangoCompatiblePassword() {

        String rawPassword = "SpringBoot-Test-2026";

        String encodedPassword = encoder.encode(rawPassword);

        System.out.println(
                "DJANGO_COMPATIBILITY_HASH=" + encodedPassword
        );

        assertTrue(
                encodedPassword.startsWith("pbkdf2_sha256$1500000$")
        );

        assertTrue(
                encoder.matches(rawPassword, encodedPassword),
                "Spring Boot should verify its generated password hash"
        );
    }

    @Test
    void shouldGenerateDifferentHashesForSamePassword() {

        String rawPassword = "SpringBoot-Test-2026";

        String firstHash = encoder.encode(rawPassword);
        String secondHash = encoder.encode(rawPassword);

        assertNotEquals(
                firstHash,
                secondHash,
                "Each password hash should have a unique random salt"
        );

        assertTrue(encoder.matches(rawPassword, firstHash));
        assertTrue(encoder.matches(rawPassword, secondHash));
    }
}
