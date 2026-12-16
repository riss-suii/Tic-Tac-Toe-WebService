package com.svi.dto.response;

import java.util.List;

public class GameListResponse extends MessageResponse {

    private List<GameIdDto> list;

    public GameListResponse() {
    }

    public GameListResponse(List<GameIdDto> list, String msg) {
        super(msg);
        this.list = list;
    }

    public List<GameIdDto> getList() {
        return list;
    }

    public void setList(List<GameIdDto> list) {
        this.list = list;
    }
}
