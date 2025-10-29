package com.gameon.api.mapper;

import com.gameon.api.dto.CreateGameRequest;
import com.gameon.api.dto.GameResponse;
import com.gameon.api.dto.UpdateGameRequest;
import com.gameon.api.model.Game;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface GameMapper {

    GameResponse toGameResponse(Game game);

    Game toGame(GameResponse gameResponse);

    Game toGame(CreateGameRequest createGameRequest);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "title", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "likes", ignore = true)
    Game toGame(UpdateGameRequest updateGameRequest);

    List<GameResponse> toGameResponseList(List<Game> games);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "title", ignore = true)
    @Mapping(target = "version", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void transferUpdates(Game gameUpdates, @MappingTarget Game existingGame);


}
