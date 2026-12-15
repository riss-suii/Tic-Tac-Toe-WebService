package com.svi.repository;

import com.svi.model.Move;
import java.io.IOException;
import java.util.List;

public interface MoveRepository {
    void save(Move move);
    List<String> findAllGameIds();
    List<Move> findByGame(String gameId);
    List<Move> findByPlayer(String playerId);
}
