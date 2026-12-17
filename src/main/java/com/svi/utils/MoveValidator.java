package com.svi.utils;

import com.svi.constant.Messages;
import com.svi.dto.request.SaveMoveRequest;
import com.svi.exception.InvalidRequestException;
import com.svi.model.Move;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

public final class MoveValidator {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss").withResolverStyle(ResolverStyle.STRICT);

    private MoveValidator() {
    }

    public static Move validate(SaveMoveRequest request) {
        String gameId = request.getGameid().toLowerCase(Locale.ROOT);
        String playerId = request.getPlayerid().toLowerCase(Locale.ROOT);
        if (gameId.equals(playerId)) throw new InvalidRequestException(Messages.SAME_IDS);

        try {
            LocalDateTime.parse(request.getDatesave(), DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new InvalidRequestException(Messages.DATE_SAVE_INVALID);
        }
        return new Move(gameId, playerId, request.getPlayerName().trim(), request.getSymbol(),
                request.getLocation(), request.getDatesave());
    }
}
