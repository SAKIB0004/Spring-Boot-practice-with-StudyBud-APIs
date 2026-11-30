package com.studybud.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTopicRequest(

        @NotBlank(message = "Topic name cannot be empty.")
        @Size(max = 50, message = "Topic name cannot exceed 50 characters.")
        String name

) {
}