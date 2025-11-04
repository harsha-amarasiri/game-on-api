package com.gameon.api.mapper;

import com.gameon.api.dto.PageResponse;
import com.gameon.api.dto.PlayerResponse;
import com.gameon.api.model.Player;
import org.springframework.data.domain.Page;

public interface PlayersMapper {

    PlayerResponse toPlayerResponse(Player player);

    PageResponse<PlayerResponse> toPlayerResponsePage(Page<Player> players);

}
