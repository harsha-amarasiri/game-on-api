package com.gameon.api.service;

import com.gameon.api.model.Game;

import java.util.List;

public interface GamesService {

    List<Game> getAllGames();

    Game createGame(Game game);

    void deleteGame(Long id);
}
