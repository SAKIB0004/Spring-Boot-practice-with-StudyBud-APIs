package com.studybud.dto.request;

public record LoginRequest(
        String email,
        String password
) {
}