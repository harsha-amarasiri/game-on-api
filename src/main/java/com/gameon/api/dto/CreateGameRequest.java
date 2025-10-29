package com.gameon.api.dto;

import jakarta.validation.constraints.NotEmpty;
import org.hibernate.validator.constraints.Length;

public record CreateGameRequest(
        @NotEmpty
        @Length(min = 3, max = 255)
        String title,

        @NotEmpty
        @Length(min = 10, max = 1000)
        String description
) {
}
