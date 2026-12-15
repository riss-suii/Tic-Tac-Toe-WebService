package com.svi.dto.request;

import com.svi.utils.Patterns;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

public class SaveMoveRequest {

    @NotNull(message = "gameid is required")
    @Pattern(regexp = Patterns.UUID, message = "gameid must be a UUID")
    private String gameid;

    @NotNull(message = "playerid is required")
    @Pattern(regexp = Patterns.UUID, message = "playerid must be a UUID")
    private String playerid;

    @NotNull(message = "symbol is required")
    @Pattern(regexp = Patterns.SYMBOL, message = "symbol must be X or O")
    private String symbol;

    @NotNull(message = "location is required")
    @Min(value = 0, message = "location must be 0 to 8")
    @Max(value = 8, message = "location must be 0 to 8")
    private Integer location;

    @NotNull(message = "datesave is required")
    @Pattern(regexp = Patterns.DATE_TIME, message = "datesave must be yyyy-MM-dd HH:mm:ss")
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
