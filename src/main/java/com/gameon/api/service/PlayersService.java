package com.gameon.api.service;

import com.gameon.api.model.Player;
import org.springframework.data.domain.Page;

public interface PlayersService {
    Page<Player> getAllPlayers(Integer page, Integer size);
}
