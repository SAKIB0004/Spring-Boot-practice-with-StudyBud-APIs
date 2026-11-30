package com.studybud.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public record MessageResponse(
        Long id,
        Long user,
        Long room,
        String body,
        LocalDateTime updated,
        LocalDateTime created
) {
}