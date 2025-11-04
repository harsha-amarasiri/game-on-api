package com.gameon.api.repository;

import com.gameon.api.model.Game;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GamesRepository extends SoftDeleteAwareRepository<Game, Long>, JpaSpecificationExecutor<Game> {
    Optional<Game> findByTitleIgnoreCase(String title);

    @Query(value = """
            SELECT pg.game_id, COUNT(pg.player_id) as player_count
            FROM GL_PLAYER_GAMES pg
            GROUP BY pg.game_id
            ORDER BY COUNT(pg.player_id) DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<Object[]> findTopLovedGames(@Param("limit") int limit);


}
