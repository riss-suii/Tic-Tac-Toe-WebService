package com.svi.service.impl;

import com.svi.model.Move;
import com.svi.repository.MoveRepository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

final class MoveOrdering {
    private static final Comparator<Move> BY_DATE = Comparator.comparing(Move::getDateSave);

    private MoveOrdering() {
    }

    static List<Move> byDate(List<Move> moves) {
        List<Move> sorted = new ArrayList<>(moves);
        sorted.sort(BY_DATE);
        return sorted;
    }

    static List<String> gameIdsByDate(MoveRepository repository, Collection<String> gameIds) {
        List<String[]> keyed = new ArrayList<>();
        for (String gameId : gameIds) {
            List<Move> moves = byDate(repository.findByGame(gameId));
            String firstDate = moves.isEmpty() ? "" : moves.get(0).getDateSave();
            keyed.add(new String[]{firstDate, gameId});
        }
        keyed.sort(Comparator.<String[], String>comparing(entry -> entry[0]).thenComparing(entry -> entry[1]));

        List<String> ordered = new ArrayList<>();
        for (String[] entry : keyed) {
            ordered.add(entry[1]);
        }
        return ordered;
    }
}
