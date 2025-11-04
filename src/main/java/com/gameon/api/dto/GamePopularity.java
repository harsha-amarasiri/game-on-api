package com.gameon.api.dto;

import java.util.UUID;

public record GamePopularity(
        UUID gameId,
        Long loveCount
) {
}
