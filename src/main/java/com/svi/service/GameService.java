package com.svi.service;

import com.svi.dto.request.SaveMoveRequest;
import com.svi.model.Move;

import java.util.List;

public interface GameService {
    void saveMove(SaveMoveRequest request);

    List<Move> getMoves(String gameId);
}
