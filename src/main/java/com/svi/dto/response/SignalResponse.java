package com.svi.dto.response;

import java.util.List;

public class SignalResponse extends MessageResponse {
    private String key;
    private Integer round;
    private List<String> rematch;
    private List<String> leave;

    public SignalResponse() {
    }

    public SignalResponse(String key, Integer round, List<String> rematch, List<String> leave, String msg) {
        super(msg);
        this.key = key;
        this.round = round;
        this.rematch = rematch;
        this.leave = leave;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public Integer getRound() {
        return round;
    }

    public void setRound(Integer round) {
        this.round = round;
    }

    public List<String> getRematch() {
        return rematch;
    }

    public void setRematch(List<String> rematch) {
        this.rematch = rematch;
    }

    public List<String> getLeave() {
        return leave;
    }

    public void setLeave(List<String> leave) {
        this.leave = leave;
    }
}
