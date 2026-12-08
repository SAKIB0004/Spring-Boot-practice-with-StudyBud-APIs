package com.studybud.util;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;

public final class AdminRoomCursor {

    private AdminRoomCursor() {
    }

    public record Cursor(
            String direction,
            LocalDateTime created,
            Long id
    ) {}

    public static String encode(
            String direction,
            LocalDateTime created,
            Long id
    ) {
        String value = direction + "|" + created + "|" + id;

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(
                        value.getBytes(StandardCharsets.UTF_8)
                );
    }

    public static Cursor decode(String encodedCursor) {
        try {
            String decoded = new String(
                    Base64.getUrlDecoder().decode(encodedCursor),
                    StandardCharsets.UTF_8
            );

            String[] parts = decoded.split("\\|");

            if (parts.length != 3
                    || (!parts[0].equals("next")
                    && !parts[0].equals("prev"))) {
                throw new IllegalArgumentException();
            }

            return new Cursor(
                    parts[0],
                    LocalDateTime.parse(parts[1]),
                    Long.parseLong(parts[2])
            );

        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Invalid cursor.");
        }
    }
}