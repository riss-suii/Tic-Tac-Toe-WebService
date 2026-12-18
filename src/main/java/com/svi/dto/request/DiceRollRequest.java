package com.svi.dto.request;

import com.svi.constant.Messages;
import com.svi.utils.Patterns;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

public class DiceRollRequest {
    public static final int MIN_ROUND = 1;
    public static final int MAX_ROUND = 100000;

    @NotNull(message = Messages.GAME_KEY_REQUIRED)
    @Pattern(regexp = Patterns.GAME_KEY, message = Messages.GAME_KEY_INVALID)
    private String key;

    @NotNull(message = Messages.SYMBOL_REQUIRED)
    @Pattern(regexp = Patterns.SYMBOL, message = Messages.SYMBOL_INVALID)
    private String tile;

    @NotNull(message = Messages.ROUND_REQUIRED)
    @Min(value = MIN_ROUND, message = Messages.ROUND_INVALID)
    @Max(value = MAX_ROUND, message = Messages.ROUND_INVALID)
    private Integer round;

    public DiceRollRequest() {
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
}
