package com.svi.dto.request;

import com.svi.constant.Messages;
import com.svi.utils.Patterns;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

public class SaveMoveRequest {
    public static final int MIN_LOCATION = 0;
    public static final int MAX_LOCATION = 8;

    @NotNull(message = Messages.GAME_ID_REQUIRED)
    @Pattern(regexp = Patterns.UUID, message = Messages.GAME_ID_INVALID)
    private String gameid;

    @NotNull(message = Messages.PLAYER_ID_REQUIRED)
    @Pattern(regexp = Patterns.UUID, message = Messages.PLAYER_ID_INVALID)
    private String playerid;

    @NotNull(message = Messages.PLAYER_NAME_REQUIRED)
    @Pattern(regexp = Patterns.PLAYER_NAME, message = Messages.PLAYER_NAME_INVALID)
    private String playerName;

    @NotNull(message = Messages.SYMBOL_REQUIRED)
    @Pattern(regexp = Patterns.SYMBOL, message = Messages.SYMBOL_INVALID)
    private String symbol;

    @NotNull(message = Messages.LOCATION_REQUIRED)
    @Min(value = MIN_LOCATION, message = Messages.LOCATION_INVALID)
    @Max(value = MAX_LOCATION, message = Messages.LOCATION_INVALID)
    private Integer location;

    @NotNull(message = Messages.DATE_SAVE_REQUIRED)
    @Pattern(regexp = Patterns.DATE_TIME, message = Messages.DATE_SAVE_INVALID)
    private String datesave;

    public SaveMoveRequest() {
    }

    public String getGameid() {
        return gameid;
    }

    public void setGameid(String gameid) {
        this.gameid = gameid;
    }

    public String getPlayerid() {
        return playerid;
    }

    public void setPlayerid(String playerid) {
        this.playerid = playerid;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public Integer getLocation() {
        return location;
    }

    public void setLocation(Integer location) {
        this.location = location;
    }

    public String getDatesave() {
        return datesave;
    }

    public void setDatesave(String datesave) {
        this.datesave = datesave;
    }
}
