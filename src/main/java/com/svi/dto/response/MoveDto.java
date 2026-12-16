package com.svi.dto.response;

public class MoveDto {

    private String gameid;
    private String playerid;
    private String playerName;
    private String symbol;
    private int location;
    private String datesave;

    public MoveDto() {
    }

    public MoveDto(String gameid, String playerid, String playerName, String symbol, int location, String datesave) {
        this.gameid = gameid;
        this.playerid = playerid;
        this.playerName = playerName;
        this.symbol = symbol;
        this.location = location;
        this.datesave = datesave;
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

    public int getLocation() {
        return location;
    }

    public void setLocation(int location) {
        this.location = location;
    }

    public String getDatesave() {
        return datesave;
    }

    public void setDatesave(String datesave) {
        this.datesave = datesave;
    }
}
