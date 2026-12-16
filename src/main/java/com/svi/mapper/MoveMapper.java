package com.svi.mapper;

import com.svi.dto.response.GameIdDto;
import com.svi.dto.response.MoveDto;
import com.svi.dto.response.PlayerIdDto;
import com.svi.model.Move;

import java.util.ArrayList;
import java.util.List;

public final class MoveMapper {

    private MoveMapper() {
    }

    public static MoveDto toDto(Move move) {
        return new MoveDto(
                move.getGameId(),
                move.getPlayerId(),
                move.getPlayerName(),
                move.getSymbol(),
                move.getLocation(),
                move.getDateSave());
    }

    public static List<MoveDto> toMoveDtos(List<Move> moves) {
        List<MoveDto> dtos = new ArrayList<>();
        for (Move move : moves) {
            dtos.add(toDto(move));
        }
        return dtos;
    }

    public static List<GameIdDto> toGameIdDtos(List<String> gameIds) {
        List<GameIdDto> dtos = new ArrayList<>();
        for (String gameId : gameIds) {
            dtos.add(new GameIdDto(gameId));
        }
        return dtos;
    }

    public static List<PlayerIdDto> toPlayerIdDtos(List<String> playerIds) {
        List<PlayerIdDto> dtos = new ArrayList<>();
        for (String playerId : playerIds) {
            dtos.add(new PlayerIdDto(playerId));
        }
        return dtos;
    }
}
