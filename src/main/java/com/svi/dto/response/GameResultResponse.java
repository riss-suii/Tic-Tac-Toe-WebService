package com.svi.dto.response;

public class GameResultResponse extends MessageResponse {
    private String gameid;
    private String result;

    public GameResultResponse() { }
    public GameResultResponse(String gameid, String result, String msg) {
        super(msg);
        this.gameid = gameid;
        this.result = result;
    }
    public String getGameid() { return gameid; }
    public void setGameid(String gameid) { this.gameid = gameid; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
}
