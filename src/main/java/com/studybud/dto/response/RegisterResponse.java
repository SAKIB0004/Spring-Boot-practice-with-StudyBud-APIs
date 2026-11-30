
package com.studybud.dto.response;

public record RegisterResponse(
        Long id,
        String username,
        String email,
        String name,
        String role
) {
}
