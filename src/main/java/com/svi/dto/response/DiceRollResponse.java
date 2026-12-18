package com.svi.dto.response;

public class DiceRollResponse extends MessageResponse {
    private String key;
    private String tile;
    private Integer round;
    private String status;
    private boolean xReady;
    private boolean oReady;
    private long delayMs;
    private long startAt;

    public DiceRollResponse() {
    }

    public DiceRollResponse(String key, String tile, Integer round, String status,
                             boolean xReady, boolean oReady, long delayMs, long startAt, String msg) {
        super(msg);
        this.key = key;
        this.tile = tile;
        this.round = round;
        this.status = status;
        this.xReady = xReady;
        this.oReady = oReady;
        this.delayMs = delayMs;
        this.startAt = startAt;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getTile() {
        return tile;
    }

    public void setTile(String tile) {
        this.tile = tile;
    }

    public Integer getRound() {
        return round;
    }

    public void setRound(Integer round) {
        this.round = round;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isxReady() {
        return xReady;
    }

    public void setxReady(boolean xReady) {
        this.xReady = xReady;
    }

    public boolean isoReady() {
        return oReady;
    }

    public void setoReady(boolean oReady) {
        this.oReady = oReady;
    }

    public long getDelayMs() {
        return delayMs;
    }

    public void setDelayMs(long delayMs) {
        this.delayMs = delayMs;
    }

    public long getStartAt() {
        return startAt;
    }

    public void setStartAt(long startAt) {
        this.startAt = startAt;
    }
}
