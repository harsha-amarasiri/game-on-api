package com.gameon.api.service.impl;

import com.gameon.api.exception.DataIntegrityViolationException;
import com.gameon.api.exception.ErrorTypes;
import com.gameon.api.exception.ResourceAlreadyExistsException;
import com.gameon.api.exception.ResourceNotFoundException;
import com.gameon.api.mapper.GameMapper;
import com.gameon.api.model.Game;
import com.gameon.api.model.Status;
import com.gameon.api.repository.GamesRepository;
import com.gameon.api.service.GamesService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of the GamesService interface.
 * This implementation uses the SoftDelete pattern with a SoftDeletable Repository to perform CRUD operations on Games.
 * Uses Functional style methods to demonstrate the use of Lambdas.
 * -- I wrote this manually :)
 */
@Service
@Slf4j
@Transactional
public class GamesServiceImpl implements GamesService {

    private final GamesRepository gamesRepository;
    private final GameMapper gameMapper;

    @Autowired
    public GamesServiceImpl(GamesRepository gamesRepository, GameMapper gameMapper) {
        this.gamesRepository = gamesRepository;
        this.gameMapper = gameMapper;
    }

    public List<Game> getAllGames() {
        return this.gamesRepository.findAll();
    }

    @Override
    public Game createGame(Game game) {

        log.debug("Creating game with title: {}", game.getTitle());

        // check if the game already exists
        checkGameIfExists(game.getTitle());

        // Business Rule: set default values for new games (Likes = 0, Status = ACTIVE)
        game.setLikes(0);
        game.setStatus(Status.ACTIVE);


        // persist the game
        var created = this.gamesRepository.save(game);

        log.info("Game with id {} created", created.getId());

        return created;
    }

    @Override
    public Game updateGame(Long id, Game gameUpdates) {
        log.debug("Updating game with id: {}", id);

        // check if the game exists
        var existingGame = getGameIfExists(id);

        // handle title updates (title has a unique constraint)
        if (!existingGame.getTitle().equalsIgnoreCase(gameUpdates.getTitle())) {
            try {
                checkGameIfExists(gameUpdates.getTitle());
            } catch (ResourceAlreadyExistsException e) {
                log.warn("Game with title {} already exists. Denying update", gameUpdates.getTitle());
                throw new DataIntegrityViolationException(
                        "Game with title " + gameUpdates.getTitle() + " already exists",
                        e.getCause(),
                        ErrorTypes.DATA_INTEGRITY_VIOLATION
                );
            }
        }


        // apply updates
        this.gameMapper.transferUpdates(gameUpdates, existingGame);

        // persist
        var updatedGame = this.gamesRepository.save(existingGame);

        log.info("Game with id {} and title {} updated", id, updatedGame.getTitle());

        return updatedGame;
    }

    @Override
    public Game updateGameStatus(Long id, Status status) {
        log.debug("Updating game with id: {} to status {}", id, status);

        var game = getGameIfExists(id);

        game.setStatus(status);

        var updatedGame = this.gamesRepository.save(game);

        log.info("Game with id {} updated to status {}", id, status);

        return updatedGame;

    }

    @Override
    public void deleteGame(Long id) {
        log.debug("Deleting game with id: {}", id);

        // check if the game exists
        var game = getGameIfExists(id);

        // Business Rule: Deleted games must be set to INACTIVE status
        game.setStatus(Status.INACTIVE);

        //persist
        this.gamesRepository.delete(game);

        log.info("Game with id {} deleted", id);

    }

    private Game getGameIfExists(Long id) {
        return this.gamesRepository.findById(id)
                .orElseThrow(
                        () -> {
                            log.warn("Game with id {} not found", id);
                            return new ResourceNotFoundException("Game with id " + id + " not found");
                        }
                );
    }

    private Game getGameIfExists(String title) {
        return this.gamesRepository.findByTitleIgnoreCase(title)
                .orElseThrow(
                        () -> {
                            log.warn("Game with title {} not found", title);
                            return new ResourceNotFoundException("Game with title " + title + " not found");
                        }
                );
    }

    private void checkGameIfExists(String title) {
        if (this.gamesRepository.findByTitleIgnoreCase(title).isPresent()) {
            throw new ResourceAlreadyExistsException("Game with title " + title + " already exists");
        }
    }


}
