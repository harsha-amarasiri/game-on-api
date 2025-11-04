package com.gameon.api.controller;

import com.gameon.api.constants.PaginationConstants;
import com.gameon.api.dto.*;
import com.gameon.api.mapper.GameMapper;
import com.gameon.api.model.Game;
import com.gameon.api.model.Genre;
import com.gameon.api.model.Status;
import com.gameon.api.service.GamesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/games")
@Validated // <= enable request parameter validation
@Tag(name = "Games", description = "Operations pertaining to games")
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

    // Endpoint is selected because it's a summary of popular games
    @GetMapping("/summary/popular")
    public ResponseEntity<List<GamePopularity>> getMostPopularGames(@RequestParam(value = "count", required = false, defaultValue = "5") Integer count) {

        var popularGames = this.gamesService.getMostPopularGames(count);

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

    @GetMapping("/search")
    public ResponseEntity<PageResponse<GameResponse>> searchGames(
            @Parameter(description = "Filter by game title (partial match, case-insensitive)")
            @RequestParam(required = false)
            @Size(max = 100, message = "Title must not exceed 100 characters")
            String title,

            @Parameter(description = "Filter by description (partial match, case-insensitive)")
            @RequestParam(required = false)
            @Size(max = 500, message = "Description must not exceed 500 characters")
            String description,

            @Parameter(description = "Filter by game status")
            @RequestParam(required = false)
            Status status,

            @Parameter(description = "Filter by genres (can specify multiple)")
            @RequestParam(required = false)
            List<Genre> genres,

            @Parameter(description = "Minimum number of likes")
            @RequestParam(required = false)
            @Min(value = 0, message = "Minimum likes must be non-negative")
            Integer minLikes,

            @Parameter(description = "Maximum number of likes")
            @RequestParam(required = false)
            @Min(value = 0, message = "Maximum likes must be non-negative")
            Integer maxLikes,


            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0")
            @Min(value = PaginationConstants.DEFAULT_PAGE_NUMBER, message = "Page number must be non-negative")
            int page,

            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "10")
            @Min(value = PaginationConstants.MIN_PAGE_SIZE, message = "Page size must be at least " + PaginationConstants.MIN_PAGE_SIZE)
            @Max(value = PaginationConstants.MAX_PAGE_SIZE, message = "Page size must not exceed " + PaginationConstants.MAX_PAGE_SIZE)
            int size,

            @Parameter(description = "Sort field (title, status, likes, createdAt, lastModifiedAt)")
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_SORT_BY) String sortBy,

            @Parameter(description = "Sort direction (ASC, DESC)")
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_SORT_DIRECTION) String sortDirection) {

        Page<Game> gamesPage = this.gamesService.searchGames(
                title, description, status, genres, minLikes, maxLikes,
                page, size, sortBy, sortDirection
        );

        PageResponse<GameResponse> response = gameMapper.toGameResponsePage(gamesPage);

        return ResponseEntity.ok(response);
    }


}
