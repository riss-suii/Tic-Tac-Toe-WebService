package com.svi.service;

import com.svi.constant.Messages;
import com.svi.dto.request.SaveMoveRequest;
import com.svi.exception.InvalidRequestException;
import com.svi.exception.RecordNotFoundException;
import com.svi.model.Move;
import com.svi.repository.MoveRepository;
import com.svi.utils.FlatFileUtil;
import com.svi.utils.GameResult;
import com.svi.utils.MoveValidator;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.Locale;

@ApplicationScoped
public class GameService {

    private final MoveRepository repository;

    @Inject
    public GameService(MoveRepository repository) {
        this.repository = repository;
    }

    /** Required by CDI to create the client proxy. */
    protected GameService() {
        this.repository = null;
    }

    public Move saveMove(SaveMoveRequest request) {
        Move move = MoveValidator.validate(request);
        repository.save(move);
        return move;
    }

    public List<String> listGameIds() {
        return repository.findAllGameIds();
    }

    public List<Move> getMoves(String gameId) {
        String id = requireUuid(gameId);
        List<Move> moves = repository.findByGame(id);
        if (moves.isEmpty()) throw new RecordNotFoundException(String.format(Messages.GAME_NOT_FOUND, id));
        return moves;
    }

    public String getResult(String gameId) {
        return GameResult.of(getMoves(gameId));
    }

    static String requireUuid(String value) {
        if (!FlatFileUtil.isUuid(value)) throw new InvalidRequestException(Messages.ID_INVALID);
        return value.toLowerCase(Locale.ROOT);
    }
}
