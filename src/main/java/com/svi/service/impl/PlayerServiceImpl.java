package com.svi.service.impl;

import com.svi.constant.Messages;
import com.svi.exception.RecordNotFoundException;
import com.svi.repository.MoveRepository;
import com.svi.service.PlayerService;
import com.svi.utils.MoveOrdering;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.Locale;

@ApplicationScoped
public class PlayerServiceImpl implements PlayerService {
    private final MoveRepository repository;

    @Inject
    public PlayerServiceImpl(MoveRepository repository) {
        this.repository = repository;
    }

    protected PlayerServiceImpl() {
        this.repository = null;
    }

    @Override
    public List<String> getGameIds(String playerId) {
        List<String> gameIds = repository.findGameIdsByPlayer(playerId.toLowerCase(Locale.ROOT));
        if (gameIds.isEmpty()) {
            throw new RecordNotFoundException(String.format(Messages.PLAYER_NOT_FOUND, playerId));
        }
        return MoveOrdering.gameIdsByDate(repository, gameIds);
    }
}
