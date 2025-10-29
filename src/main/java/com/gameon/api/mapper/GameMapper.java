package com.gameon.api.mapper;

import com.gameon.api.dto.CreateGameRequest;
import com.gameon.api.dto.GameResponse;
import com.gameon.api.dto.PageResponse;
import com.gameon.api.dto.UpdateGameRequest;
import com.gameon.api.model.Game;
import org.mapstruct.*;
import org.springframework.data.domain.Page;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface GameMapper {

    GameResponse toGameResponse(Game game);

    Game toGame(GameResponse gameResponse);

    Game toGame(CreateGameRequest createGameRequest);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "likes", ignore = true)
    Game toGame(UpdateGameRequest updateGameRequest);

    List<GameResponse> toGameResponsePage(List<Game> games);

//    @Mapping(target = "content", source = "content")
//    @Mapping(target = "currentPage", source = "number")
//    @Mapping(target = "pageSize", source = "size")
//    @Mapping(target = "totalPages", source = "totalPages")
//    @Mapping(target = "totalElements", source = "totalElements")
    PageResponse<GameResponse> toGameResponsePage(Page<Game> games);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void transferUpdates(Game gameUpdates, @MappingTarget Game existingGame);


}
