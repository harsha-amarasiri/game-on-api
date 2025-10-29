package com.gameon.api.service;

import com.gameon.api.model.Game;
import com.gameon.api.model.Status;

import java.util.List;

public interface GamesService {

    List<Game> getAllGames();

    Game createGame(Game game);

    void deleteGame(Long id);

    Game updateGame(Long id, Game gameUpdate);

    Game updateGameStatus(Long id, Status status);
}
