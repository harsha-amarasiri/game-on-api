package com.gameon.api.dto;

import com.gameon.api.model.Genre;
import jakarta.validation.constraints.NotEmpty;
import org.hibernate.validator.constraints.Length;

import java.util.List;

public record UpdateGameRequest(

        @NotEmpty
        @Length(min = 3, max = 255)
        String title,

        @NotEmpty
        @Length(min = 10, max = 1000)
        String description,

        @NotEmpty
        List<Genre> genres
) {
}
