package com.gameon.api.service.impl;

import com.gameon.api.exception.ResourceAlreadyExistsException;
import com.gameon.api.exception.ResourceNotFoundException;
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

    @Autowired
    public GamesServiceImpl(GamesRepository gamesRepository) {
        this.gamesRepository = gamesRepository;
    }

    public List<Game> getAllGames() {
        return this.gamesRepository.findAll();
    }

    @Override
    public Game createGame(Game game) {

        log.debug("Creating game with title: {}", game.getTitle());

        // check if the game already exists
        this.gamesRepository.findByTitleIgnoreCase(game.getTitle())
                .ifPresent(
                        existingGame -> {
                            log.warn("Game with title {} already exists", game.getTitle());
                            throw new ResourceAlreadyExistsException("Game with title " + game.getTitle() + " already exists");
                        }
                );

        // Business Rule: set default values for new games (Likes = 0, Status = ACTIVE)
        game.setLikes(0);
        game.setStatus(Status.ACTIVE);


        // persist the game
        var created = this.gamesRepository.save(game);

        log.info("Game with id {} created", created.getId());

        return created;
    }

    @Override
    public void deleteGame(Long id) {
        log.debug("Deleting game with id: {}", id);

        // check if the game exists
        var game = this.gamesRepository.findById(id)
                .orElseThrow(
                        () -> {
                            log.warn("Game with id {} not found", id);
                            return new ResourceNotFoundException("Game with id " + id + " not found");
                        }
                );

        // Business Rule: Deleted games must be set to INACTIVE status
        game.setStatus(Status.INACTIVE);

        //persist
        this.gamesRepository.delete(game);

        log.info("Game with id {} deleted", id);

    }

}
