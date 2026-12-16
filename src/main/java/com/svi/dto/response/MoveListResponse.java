package com.svi.dto.response;

import java.util.List;

public class MoveListResponse extends MessageResponse {

    private List<MoveDto> list;

    public MoveListResponse() {
    }

    public MoveListResponse(List<MoveDto> list, String msg) {
        super(msg);
        this.list = list;
    }

    public List<MoveDto> getList() {
        return list;
    }

    public void setList(List<MoveDto> list) {
        this.list = list;
    }
}
