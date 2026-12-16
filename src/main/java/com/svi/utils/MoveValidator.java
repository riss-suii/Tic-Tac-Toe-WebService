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

    public static Move validate(SaveMoveRequest r) {
        if (r == null) throw new InvalidRequestException(Messages.BODY_MISSING);

        String gameid = uuid(r.getGameid(), "gameid");
        String playerid = uuid(r.getPlayerid(), "playerid");

        if (gameid.equals(playerid)) throw new InvalidRequestException(Messages.SAME_IDS);

        String playerName = text(r.getPlayerName(), "playerName");
        if (!playerName.matches(Patterns.PLAYER_NAME)) {
            throw new InvalidRequestException(Messages.PLAYER_NAME_INVALID);
        }

        String symbol = text(r.getSymbol(), "symbol");
        if (!"X".equals(symbol) && !"O".equals(symbol)) throw new InvalidRequestException(Messages.SYMBOL_INVALID);

        Integer location = r.getLocation();
        if (location == null) throw new InvalidRequestException(Messages.LOCATION_MISSING);
        if (location < 0 || location > 8) throw new InvalidRequestException(Messages.LOCATION_INVALID);

        String datesave = text(r.getDatesave(), "datesave");
        try {
            LocalDateTime.parse(datesave, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new InvalidRequestException(Messages.DATE_SAVE_INVALID);
        }
        return new Move(gameid, playerid, playerName.trim(), symbol, location, datesave);
    }

    private static String text(String value, String field) {
        if (value == null) throw new InvalidRequestException(String.format(Messages.FIELD_MISSING, field));
        return value;
    }

    private static String uuid(String value, String field) {
        String s = text(value, field);
        if (!FlatFileUtil.isUuid(s)) throw new InvalidRequestException(String.format(Messages.FIELD_NOT_UUID, field));
        return s.toLowerCase(Locale.ROOT);
    }
}
