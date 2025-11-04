package com.gameon.api.service;

import com.gameon.api.model.Game;
import com.gameon.api.model.Genre;
import com.gameon.api.model.Status;
import org.springframework.data.domain.Page;

import java.util.List;

public interface GamesService {

    Page<Game> getAllGames(Integer page, Integer size);

    Game getGame(Long id);

    Game createGame(Game game);

    void deleteGame(Long id);

    Game updateGame(Long id, Game gameUpdate);

    Game updateGameStatus(Long id, Status status);

    Page<Game> searchGames(String title, String description, Status status, List<Genre> genres, Integer minLikes, Integer maxLikes, int page, int size, String sortBy, String sortDirection);

    Object getMostPopularGames(Integer count);
}
