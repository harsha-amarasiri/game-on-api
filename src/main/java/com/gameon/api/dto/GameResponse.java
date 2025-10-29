package com.gameon.api.dto;

import com.gameon.api.model.Genre;

import java.util.List;

public record GameResponse(
        Long id,
        String title,
        String description,
        Integer likes,
        String status,
        List<Genre> genres
) {
}
