package com.svi.utils;

import com.svi.model.Move;
import com.svi.repository.MoveRepository;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public final class MoveOrdering {
    private static final Comparator<Move> BY_DATE = Comparator.comparing(Move::getDateSave);

    private MoveOrdering() {
    }

    public static List<Move> byDate(List<Move> moves) {
        List<Move> sorted = new ArrayList<>(moves);
        sorted.sort(BY_DATE);
        return sorted;
    }

    public static List<String> gameIdsByDate(MoveRepository repository, Collection<String> gameIds) {
        List<Map.Entry<String, String>> keyed = new ArrayList<>();
        for (String gameId : gameIds) {
            List<Move> moves = byDate(repository.findByGame(gameId));
            String firstDate = moves.stream().findFirst().map(Move::getDateSave).orElse("");
            keyed.add(new AbstractMap.SimpleEntry<>(firstDate, gameId));
        }
        keyed.sort(Comparator.<Map.Entry<String, String>, String>comparing(entry -> entry.getKey())
                .thenComparing(entry -> entry.getValue()));

        List<String> ordered = new ArrayList<>();
        for (Map.Entry<String, String> entry : keyed) {
            ordered.add(entry.getValue());
        }
        return ordered;
    }
}
