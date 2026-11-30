
package com.studybud.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateRoomRequest(

        @NotBlank(message = "This field is required.")
        @Size(max = 200, message = "Ensure this field has no more than 200 characters.")
        String name,

        String description,

        List<Long> topics

) {
}
