package com.svi.service.impl;

import com.svi.constant.Limits;
import com.svi.constant.Messages;
import com.svi.dto.request.DiceRollRequest;
import com.svi.dto.response.DiceRollResponse;
import com.svi.exception.InvalidRequestException;
import com.svi.service.DiceRollService;
import com.svi.utils.Patterns;

import javax.enterprise.context.ApplicationScoped;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

@ApplicationScoped
public class DiceRollServiceImpl implements DiceRollService {

    private static final long GRACE_MS = 1200;
    private static final long WAITING_TTL_MS = 10L * 60 * 1000;
    private static final long GO_HOLD_MS = 60L * 1000;
    private static final long START_AT_NOT_SET = 0L;
    private static final Pattern GAME_KEY = Pattern.compile(Patterns.GAME_KEY);

    private static final class RollState {
        private boolean xReady;
        private boolean oReady;
        private long startAtMillis;
        private long touchedAtMillis;
    }

    private final Map<String, RollState> rolls = new HashMap<>();

    protected DiceRollServiceImpl() {
    }

    @Override
    public synchronized DiceRollResponse roll(DiceRollRequest request) {
        if (request == null) throw new InvalidRequestException(Messages.BODY_REQUIRED);
        String key = request.getKey() == null ? "" : request.getKey().trim().toUpperCase(Locale.ROOT);
        if (!GAME_KEY.matcher(key).matches()) throw new InvalidRequestException(Messages.GAME_KEY_INVALID);
        String tile = request.getTile();
        if (!"X".equals(tile) && !"O".equals(tile)) throw new InvalidRequestException(Messages.SYMBOL_INVALID);
        Integer round = request.getRound();
        if (round == null) throw new InvalidRequestException(Messages.ROUND_REQUIRED);
        if (round < Limits.MIN_ROUND || round > Limits.MAX_ROUND) throw new InvalidRequestException(Messages.ROUND_INVALID);

        long now = System.currentTimeMillis();
        removeExpired(now);

        String id = key + "#" + round;
        RollState state = rolls.get(id);
        if (state == null) {
            state = new RollState();
            rolls.put(id, state);
        }
        if ("X".equals(tile)) state.xReady = true;
        else state.oReady = true;
        state.touchedAtMillis = now;

        if (state.xReady && state.oReady && state.startAtMillis == START_AT_NOT_SET) {
            state.startAtMillis = now + GRACE_MS;
        }

        boolean go = state.xReady && state.oReady;
        long delayMs = go ? Math.max(0, state.startAtMillis - now) : 0;
        return new DiceRollResponse(key, tile, round, go ? Messages.ROLL_STATUS_GO : Messages.ROLL_STATUS_WAIT,
                state.xReady, state.oReady, delayMs, go ? state.startAtMillis : START_AT_NOT_SET,
                go ? Messages.DICE_READY : Messages.DICE_WAITING);
    }

    private void removeExpired(long now) {
        Iterator<RollState> it = rolls.values().iterator();
        while (it.hasNext()) {
            RollState state = it.next();
            boolean expired = state.startAtMillis != START_AT_NOT_SET
                    ? now > state.startAtMillis + GO_HOLD_MS
                    : now - state.touchedAtMillis > WAITING_TTL_MS;
            if (expired) it.remove();
        }
    }
}
