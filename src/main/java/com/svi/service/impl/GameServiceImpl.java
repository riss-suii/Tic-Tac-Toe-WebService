package com.svi.service.impl;

import com.svi.constant.Messages;
import com.svi.dto.request.SaveMoveRequest;
import com.svi.exception.InvalidRequestException;
import com.svi.exception.RecordNotFoundException;
import com.svi.model.Move;
import com.svi.repository.MoveRepository;
import com.svi.service.GameService;
import com.svi.utils.FlatFileUtil;
import com.svi.utils.MoveOrdering;
import com.svi.utils.MoveValidator;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.Locale;

@ApplicationScoped
public class GameServiceImpl implements GameService {
    private final MoveRepository repository;

    @Inject
    public GameServiceImpl(MoveRepository repository) {
        this.repository = repository;
    }

    protected GameServiceImpl() {
        this.repository = null;
    }

    @Override
    public void saveMove(SaveMoveRequest request) {
        Move move = MoveValidator.validate(request);

        synchronized (FlatFileUtil.WRITE_LOCK) {
            for (Move existing : repository.findByGame(move.getGameId())) {
                if (existing.getLocation() == move.getLocation()) {
                    throw new InvalidRequestException(Messages.CELL_OCCUPIED);
                }
            }
            repository.save(move);
        }
    }

    @Override
    public List<Move> getMoves(String gameId) {
        List<Move> moves = MoveOrdering.byDate(repository.findByGame(gameId.toLowerCase(Locale.ROOT)));
        if (moves.isEmpty()) {
            throw new RecordNotFoundException(String.format(Messages.GAME_NOT_FOUND, gameId));
        }
        return moves;
    }
}
