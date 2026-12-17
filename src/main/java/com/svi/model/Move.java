package com.svi.model;

public class Move {
    private String gameId;
    private String playerId;
    private String playerName;
    private String symbol;
    private int location;
    private String dateSave;

    public Move(String gameId, String playerId, String playerName, String symbol, int location, String dateSave) {
        this.gameId = gameId;
        this.playerId = playerId;
        this.playerName = playerName;
        this.symbol = symbol;
        this.location = location;
        this.dateSave = dateSave;
    }

    public String getGameId() {
        return gameId;
    }

    public String getPlayerId() {
        return playerId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getLocation() {
        return location;
    }

    public String getDateSave() {
        return dateSave;
    }
}
