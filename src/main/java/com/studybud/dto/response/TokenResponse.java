package com.studybud.dto.response;

public record TokenResponse(
        String refresh,
        String access
) {
}