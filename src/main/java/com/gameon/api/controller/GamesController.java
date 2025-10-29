package com.gameon.api.controller;

import com.gameon.api.dto.CreateGameRequest;
import com.gameon.api.dto.GameResponse;
import com.gameon.api.mapper.GameMapper;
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
import java.util.List;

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

    @GetMapping("/")
    public ResponseEntity<List<GameResponse>> getAllGames() {


        var games = this.gamesService.getAllGames();

        if (games.isEmpty()) {
            return ResponseEntity.ok(List.of());
        }

        var gamesResponse = this.gameMapper.toGameResponseList(games);

        return ResponseEntity.ok(gamesResponse);
    }

    @Operation(summary = "Create a new game")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Game created successfully"),
            @ApiResponse(responseCode = "400", description = "Bad request"),
    })
    @PostMapping("/")
    public ResponseEntity<GameResponse> crateGame(@Valid @RequestBody CreateGameRequest createGameRequest) {
        var game = this.gameMapper.toGame(createGameRequest);

        var createdGame = this.gamesService.createGame(game);

        var gameResponse = this.gameMapper.toGameResponse(game);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdGame.getId())
                .toUri();

        return ResponseEntity.created(location).body(gameResponse);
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
