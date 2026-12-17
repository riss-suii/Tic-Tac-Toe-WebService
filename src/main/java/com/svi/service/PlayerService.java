package com.svi.service;

import com.svi.model.Move;

import java.util.List;

public interface PlayerService {

    List<String> listPlayerIds();

    List<String> getGameIds(String playerId);

    List<Move> getMoves(String playerId);
}
