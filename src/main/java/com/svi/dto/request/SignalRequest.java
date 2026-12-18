package com.svi.dto.request;

import com.svi.constant.Limits;
import com.svi.constant.Messages;
import com.svi.utils.Patterns;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

public class SignalRequest {
    @NotNull(message = Messages.PLAYER_ID_REQUIRED)
    @Pattern(regexp = Patterns.UUID, message = Messages.PLAYER_ID_INVALID)
    private String playerid;

    @NotNull(message = Messages.ROUND_REQUIRED)
    @Min(value = Limits.MIN_ROUND, message = Messages.ROUND_INVALID)
    @Max(value = Limits.MAX_ROUND, message = Messages.ROUND_INVALID)
    private Integer round;

    public SignalRequest() {
    }

    public String getPlayerid() {
        return playerid;
    }

    public void setPlayerid(String playerid) {
        this.playerid = playerid;
    }

    public Integer getRound() {
        return round;
    }

    public void setRound(Integer round) {
        this.round = round;
    }
}
