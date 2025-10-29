package com.gameon.api.repository;

import com.gameon.api.model.Game;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GamesRepository extends SoftDeleteAwareRepository<Game, Long> {
    Optional<Game> findByTitleIgnoreCase(String title);
}
