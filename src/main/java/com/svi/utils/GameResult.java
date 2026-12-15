package com.svi.utils;

import com.svi.model.Move;

import java.util.List;

public final class GameResult {

    public static final String X = "X";
    public static final String O = "O";
    public static final String DRAW = "DRAW";
    public static final String IN_PROGRESS = "IN_PROGRESS";
    private static final int[][] LINES = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}
    };

    private GameResult() {
    }

    public static String of(List<Move> moves) {
        String[] board = new String[9];
        int filled = 0;
        for (Move m : moves) {
            int cell = m.getLocation();
            if (cell < 0 || cell > 8 || board[cell] != null) continue;
            board[cell] = m.getSymbol();
            filled++;
            for (int[] line : LINES) {
                String a = board[line[0]];
                if (a != null && a.equals(board[line[1]]) && a.equals(board[line[2]])) return a;
            }
        }
        return filled == 9 ? DRAW : IN_PROGRESS;
    }
}
