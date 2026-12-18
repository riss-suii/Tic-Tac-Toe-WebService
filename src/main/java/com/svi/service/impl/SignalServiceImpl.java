package com.svi.service.impl;

import com.svi.constant.Limits;
import com.svi.constant.Messages;
import com.svi.dto.request.SignalRequest;
import com.svi.dto.response.SignalResponse;
import com.svi.exception.InvalidRequestException;
import com.svi.service.SignalService;
import com.svi.utils.FlatFileUtil;
import com.svi.utils.Patterns;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

@ApplicationScoped
public class SignalServiceImpl implements SignalService {
    private static final long SIGNAL_TTL_MS = 10L * 60 * 1000;
    private static final Pattern GAME_KEY = Pattern.compile(Patterns.GAME_KEY);

    private static final class SignalState {
        private final Set<String> rematch = new TreeSet<>();
        private final Set<String> leave = new TreeSet<>();
        private long touchedAtMillis;
    }

    private final Map<String, SignalState> signals = new HashMap<>();

    protected SignalServiceImpl() {
    }

    @Override
    public SignalResponse rematch(String key, SignalRequest request) {
        return signal(key, request, true);
    }

    @Override
    public SignalResponse leave(String key, SignalRequest request) {
        return signal(key, request, false);
    }

    @Override
    public synchronized SignalResponse signals(String key, Integer round) {
        String normalized = normalizeKey(key);
        checkRound(round);
        long now = System.currentTimeMillis();
        removeExpired(now);
        SignalState state = signals.get(id(normalized, round));
        return response(normalized, round, state, Messages.SIGNALS_FOUND);
    }

    private synchronized SignalResponse signal(String key, SignalRequest request, boolean rematch) {
        if (request == null) throw new InvalidRequestException(Messages.BODY_REQUIRED);
        String normalized = normalizeKey(key);
        if (!FlatFileUtil.isUuid(request.getPlayerid())) throw new InvalidRequestException(Messages.PLAYER_ID_INVALID);
        String playerId = request.getPlayerid().toLowerCase(Locale.ROOT);
        Integer round = request.getRound();
        checkRound(round);

        long now = System.currentTimeMillis();
        removeExpired(now);
        String id = id(normalized, round);
        SignalState state = signals.get(id);
        if (state == null) {
            state = new SignalState();
            signals.put(id, state);
        }
        (rematch ? state.rematch : state.leave).add(playerId);
        state.touchedAtMillis = now;
        return response(normalized, round, state, Messages.SIGNAL_SAVED);
    }

    private static SignalResponse response(String key, Integer round, SignalState state, String msg) {
        List<String> rematch = state == null ? new ArrayList<>() : new ArrayList<>(state.rematch);
        List<String> leave = state == null ? new ArrayList<>() : new ArrayList<>(state.leave);
        return new SignalResponse(key, round, rematch, leave, msg);
    }

    private static String normalizeKey(String key) {
        String normalized = key == null ? "" : key.trim().toUpperCase(Locale.ROOT);
        if (!GAME_KEY.matcher(normalized).matches()) throw new InvalidRequestException(Messages.GAME_KEY_INVALID);
        return normalized;
    }

    private static void checkRound(Integer round) {
        if (round == null) throw new InvalidRequestException(Messages.ROUND_REQUIRED);
        if (round < Limits.MIN_ROUND || round > Limits.MAX_ROUND) throw new InvalidRequestException(Messages.ROUND_INVALID);
    }

    private static String id(String key, Integer round) {
        return key + "#" + round;
    }

    private void removeExpired(long now) {
        Iterator<SignalState> it = signals.values().iterator();
        while (it.hasNext()) {
            if (now - it.next().touchedAtMillis > SIGNAL_TTL_MS) it.remove();
        }
    }
}
