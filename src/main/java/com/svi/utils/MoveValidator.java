package com.svi.utils;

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
        if (r == null) throw new InvalidRequestException("Body is missing");

        String gameid = uuid(r.getGameid(), "gameid");
        String playerid = uuid(r.getPlayerid(), "playerid");

        String symbol = text(r.getSymbol(), "symbol");
        if (!"X".equals(symbol) && !"O".equals(symbol)) throw new InvalidRequestException("symbol must be X or O");

        Integer location = r.getLocation();
        if (location == null) throw new InvalidRequestException("location is missing");
        if (location < 0 || location > 8) throw new InvalidRequestException("location must be 0 to 8");

        String datesave = text(r.getDatesave(), "datesave");
        try {
            LocalDateTime.parse(datesave, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new InvalidRequestException("datesave must be yyyy-MM-dd HH:mm:ss");
        }
        return new Move(gameid, playerid, symbol, location, datesave);
    }

    private static String text(String value, String field) {
        if (value == null) throw new InvalidRequestException(field + " is missing");
        return value;
    }

    private static String uuid(String value, String field) {
        String s = text(value, field);
        if (!FlatFileUtil.isUuid(s)) throw new InvalidRequestException(field + " must be a UUID");
        return s.toLowerCase(Locale.ROOT);
    }
}
