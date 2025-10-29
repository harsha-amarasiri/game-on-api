package com.gameon.api.controller;

import com.gameon.api.constants.PaginationConstants;
import com.gameon.api.dto.CreateGameRequest;
import com.gameon.api.dto.GameResponse;
import com.gameon.api.dto.PageResponse;
import com.gameon.api.dto.UpdateGameRequest;
import com.gameon.api.mapper.GameMapper;
import com.gameon.api.model.Game;
import com.gameon.api.model.Status;
import com.gameon.api.service.GamesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/games")
public class GamesController {

    private final GamesService gamesService;
    private final GameMapper gameMapper;

    @Autowired
    public GamesController(GamesService gamesService, GameMapper gameMapper) {
        this.gamesService = gamesService;
        this.gameMapper = gameMapper;
    }

    /**
     * Get all games
     *
     * @return List of games
     *
     */
    @GetMapping("/")
    public ResponseEntity<PageResponse<GameResponse>> getAllGames(
            @RequestParam(value = "page", required = false, defaultValue = PaginationConstants.DEFAULT_PAGE_NUMBER_STR) Integer page,
            @RequestParam(value = "size", required = false, defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE_STR) Integer size) {

        var games = this.gamesService.getAllGames(page, size);

        if (games.isEmpty()) {
            return ResponseEntity.ok(PageResponse.empty());
        }

        var gamesResponse = this.gameMapper.toGameResponsePage(games);

        return ResponseEntity.ok(gamesResponse);
    }


    @Operation(summary = "Get a game by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Game found"),
            @ApiResponse(responseCode = "404", description = "Game resource not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<GameResponse> getGame(@PathVariable Long id) {

        var game = this.gamesService.getGame(id);

        var gameResponse = this.gameMapper.toGameResponse(game);

        return ResponseEntity.ok(gameResponse);
    }


    @Operation(summary = "Create a new game")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Game created successfully"),
            @ApiResponse(responseCode = "400", description = "Bad request"),
    })
    @PostMapping("/")
    public ResponseEntity<GameResponse> createGame(@Valid @RequestBody CreateGameRequest createGameRequest) {
        var game = this.gameMapper.toGame(createGameRequest);

        var createdGame = this.gamesService.createGame(game);

        var gameResponse = this.gameMapper.toGameResponse(createdGame);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdGame.getId())
                .toUri();

        return ResponseEntity.created(location).body(gameResponse);
    }

    // update game details
    @Operation(summary = "Update a game")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Game updated successfully"),
            @ApiResponse(responseCode = "400", description = "Bad request"),
            @ApiResponse(responseCode = "404", description = "Game not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<GameResponse> updateGame(@PathVariable Long id, @Valid @RequestBody UpdateGameRequest updateGameRequest) {

        var gameToUpdate = this.gameMapper.toGame(updateGameRequest);

        var updatedGame = this.gamesService.updateGame(id, gameToUpdate);

        var gameResponse = this.gameMapper.toGameResponse(updatedGame);

        return ResponseEntity.ok(gameResponse);
    }

    // change game status
    @Operation(summary = "Change the status of a game")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Game status updated successfully"),
            @ApiResponse(responseCode = "400", description = "Bad request"),
            @ApiResponse(responseCode = "404", description = "Game not found")
    })
    @PutMapping("/{id}/status")
    public ResponseEntity<GameResponse> changeGameStatus(@PathVariable Long id, @RequestParam(name = "value") Status status) {
        Game updated = this.gamesService.updateGameStatus(id, status);

        GameResponse gameResponse = this.gameMapper.toGameResponse(updated);

        return ResponseEntity.ok(gameResponse);
    }


    @Operation(
            summary = "Delete a game (soft delete)",
            description = "Marks the game as deleted and sets its status to INACTIVE. The game will no longer appear in queries."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Game deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Game not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGame(
            @Parameter(description = "Game ID to delete", example = "1")
            @PathVariable Long id) {
        this.gamesService.deleteGame(id);
        return ResponseEntity.noContent().build();
    }


}
