package com.svi.service;

import com.svi.constant.Messages;
import com.svi.exception.RecordNotFoundException;
import com.svi.model.Move;
import com.svi.repository.MoveRepository;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class PlayerService {

    private final MoveRepository repository;

    @Inject
    public PlayerService(MoveRepository repository) {
        this.repository = repository;
    }

    /** Required by CDI to create the client proxy. */
    protected PlayerService() {
        this.repository = null;
    }

    public List<String> listPlayerIds() {
        return repository.findAllPlayerIds();
    }

    public List<String> getGameIds(String playerId) {
        String id = GameService.requireUuid(playerId);
        List<String> gameIds = repository.findGameIdsByPlayer(id);
        if (gameIds.isEmpty()) throw new RecordNotFoundException(String.format(Messages.PLAYER_NOT_FOUND, id));
        return gameIds;
    }

    public List<Move> getMoves(String playerId) {
        String id = GameService.requireUuid(playerId);
        List<Move> moves = new ArrayList<>();
        for (String gameId : getGameIds(id)) {
            for (Move move : repository.findByGame(gameId)) {
                if (move.getPlayerId().equals(id)) moves.add(move);
            }
        }
        return moves;
    }
}
