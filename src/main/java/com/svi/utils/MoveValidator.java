package com.svi.utils;

import com.svi.dto.request.SaveMoveRequest;
import com.svi.exceptions.InvalidRequestException;
import com.svi.model.Move;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

public final class MoveValidator {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss").withResolverStyle(ResolverStyle.STRICT);
    private static final int MAX_NAME_LENGTH = 50;

    private MoveValidator() {
    }

    public static Move validate(SaveMoveRequest r) {
        if (r == null) throw new InvalidRequestException("Body is missing");

        String gameid = uuid(r.getGameid(), "gameid");
        String playerid = uuid(r.getPlayerid(), "playerid");

        String name = text(r.getPlayerName(), "playerName").trim();
        if (name.isEmpty()) throw new InvalidRequestException("playerName is blank");
        if (name.length() > MAX_NAME_LENGTH) throw new InvalidRequestException("playerName is too long");
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c == ',' || c < 0x20) throw new InvalidRequestException("playerName must not contain a comma or line break");
        }

        String symbol = text(r.getSymbol(), "symbol");
        if (!"X".equals(symbol) && !"O".equals(symbol)) throw new InvalidRequestException("symbol must be X or O");

        int location = location(r.getLocation());

        String datesave = text(r.getDatesave(), "datesave");
        try {
            LocalDateTime.parse(datesave, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new InvalidRequestException("datesave must be yyyy-MM-dd HH:mm:ss");
        }
        return new Move(gameid, playerid, name, symbol, location, datesave);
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

    private static int location(BigDecimal value) {
        if (value == null) throw new InvalidRequestException("location is missing");
        try {
            int n = value.intValueExact();
            if (n >= 0 && n <= 8) return n;
        } catch (ArithmeticException e) {
            // not a whole number: falls through
        }
        throw new InvalidRequestException("location must be 0 to 8");
    }
}
