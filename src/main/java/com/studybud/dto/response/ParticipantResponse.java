package com.studybud.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ParticipantResponse(
        Long id,
        String username,
        String email,
        String name,
        String bio,
        String avatar,
        RoleResponse role,

        @JsonProperty("is_superuser")
        boolean isSuperuser,

        @JsonProperty("is_active")
        boolean isActive
) {
    public record RoleResponse(
            Long id,
            String name
    ) {}
}