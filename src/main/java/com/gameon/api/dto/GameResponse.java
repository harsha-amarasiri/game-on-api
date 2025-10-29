package com.gameon.api.dto;

public record GameResponse(
        Long id,
        String title,
        String description,
        Integer likes,
        String status,
        Integer version
) {
}
