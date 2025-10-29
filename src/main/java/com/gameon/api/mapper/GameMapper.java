package com.gameon.api.mapper;

import com.gameon.api.dto.CreateGameRequest;
import com.gameon.api.dto.GameResponse;
import com.gameon.api.model.Game;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface GameMapper {

    GameResponse toGameResponse(Game game);

    Game toGame(GameResponse gameResponse);

    Game toGame(CreateGameRequest createGameRequest);

    List<GameResponse> toGameResponseList(List<Game> games);

}
