package com.svi.service;

import com.svi.constant.Messages;
import com.svi.exception.RecordNotFoundException;
import com.svi.model.Move;
import com.svi.repository.MoveRepository;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@ApplicationScoped
public class PlayerService {

    @Inject
    private MoveRepository repository;

    public List<String> listPlayerIds() {
        return repository.findAllPlayerIds();
    }

    public List<Move> getMoves(String playerId) {
        String id = GameService.requireUuid(playerId);
        List<Move> moves = repository.findByPlayer(id);
        if (moves.isEmpty()) throw new RecordNotFoundException(String.format(Messages.PLAYER_NOT_FOUND, id));
        return moves;
    }

    public List<String> getGameIds(String playerId) {
        Set<String> ids = new LinkedHashSet<String>();
        for (Move move : getMoves(playerId)) {
            ids.add(move.getGameId());
        }
        return new ArrayList<String>(ids);
    }
}
