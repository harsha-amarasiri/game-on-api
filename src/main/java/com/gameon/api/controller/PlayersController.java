package com.gameon.api.controller;

import com.gameon.api.constants.PaginationConstants;
import com.gameon.api.dto.PageResponse;
import com.gameon.api.dto.PlayerResponse;
import com.gameon.api.mapper.PlayersMapper;
import com.gameon.api.service.PlayersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/players")
public class PlayersController {

    private final PlayersService playersService;
    private final PlayersMapper playersMapper;

    @Autowired
    public PlayersController(PlayersService playersService, PlayersMapper playersMapper) {
        this.playersService = playersService;
        this.playersMapper = playersMapper;
    }

    @GetMapping("/")
    public ResponseEntity<PageResponse<PlayerResponse>> getPlayers(
            @RequestParam(value = "page", required = false, defaultValue = PaginationConstants.DEFAULT_PAGE_NUMBER_STR) Integer page,
            @RequestParam(value = "size", required = false, defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE_STR) Integer size) {


        var players = this.playersService.getAllPlayers(page, size);

        if (players.isEmpty()) {
            return ResponseEntity.ok(PageResponse.empty());
        }

        var playerResponse = this.playersMapper.toPlayerResponsePage(players);
        return ResponseEntity.ok(playerResponse);
    }
}