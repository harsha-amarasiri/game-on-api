package com.gameon.api.service.impl;

import com.gameon.api.constants.PaginationConstants;
import com.gameon.api.model.Player;
import com.gameon.api.repository.PlayersRepository;
import com.gameon.api.service.PlayersService;
import com.gameon.api.util.PaginationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class PlayersServiceImpl implements PlayersService {

    private static final String DEFAULT_SORTING_FIELD = "username";

    private final PlayersRepository playersRepository;

    @Autowired
    public PlayersServiceImpl(PlayersRepository playersRepository) {
        this.playersRepository = playersRepository;
    }

    @Override
    public Page<Player> getAllPlayers(Integer page, Integer size) {

        // adding pagination to prevent backend overloading from
        Pageable pageable = PaginationUtil.getPageable(
                page,
                size,
                DEFAULT_SORTING_FIELD,
                PaginationConstants.DEFAULT_SORT_DIRECTION
        );

        return this.playersRepository.findAll(pageable);
    }
}
