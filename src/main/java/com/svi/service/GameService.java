package com.svi.service;

import com.svi.dto.request.SaveMoveRequest;
import com.svi.model.Move;

import java.util.List;

public interface GameService {

    Move saveMove(SaveMoveRequest request);

    List<String> listGameIds();

    List<Move> getMoves(String gameId);

    String getResult(String gameId);
}
