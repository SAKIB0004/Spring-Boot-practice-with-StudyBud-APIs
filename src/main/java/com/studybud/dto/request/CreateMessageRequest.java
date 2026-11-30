package com.studybud.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateMessageRequest(

        @NotBlank(message = "Message body cannot be empty.")
        @Size(max = 10000, message = "Message body is too long.")
        String body

) {
}