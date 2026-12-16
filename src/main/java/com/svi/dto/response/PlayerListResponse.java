package com.svi.dto.response;

import java.util.List;

public class PlayerListResponse extends MessageResponse {

    private List<PlayerIdDto> list;

    public PlayerListResponse() {
    }

    public PlayerListResponse(List<PlayerIdDto> list, String msg) {
        super(msg);
        this.list = list;
    }

    public List<PlayerIdDto> getList() {
        return list;
    }

    public void setList(List<PlayerIdDto> list) {
        this.list = list;
    }
}
