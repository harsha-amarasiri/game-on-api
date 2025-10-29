package com.gameon.api.service;

import com.gameon.api.model.Game;
import com.gameon.api.model.Status;
import org.springframework.data.domain.Page;

public interface GamesService {

    Page<Game> getAllGames(Integer page, Integer size);

    Game getGame(Long id);

    Game createGame(Game game);

    void deleteGame(Long id);

    Game updateGame(Long id, Game gameUpdate);

    Game updateGameStatus(Long id, Status status);
}
