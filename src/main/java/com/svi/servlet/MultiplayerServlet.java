package com.svi.servlet;

import com.svi.config.AppConfig;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Live multiplayer board shared by the two players' browsers (2 PLAYER mode).
 *
 * This is the in-memory counterpart of the GET endpoints the frontend's
 * ServerApi calls (createGame, check, board, move, roll, reset). Games live only in
 * memory for as long as the WAR runs, exactly like the course servlet this
 * replaces when the frontend is served from this WAR; finished games kept for
 * history are the REST service's job (POST /api/v1/games/save), not this one's.
 *
 * Replies are plain text, apart from the bracketed markers the frontend checks
 * for: "[GAME ALREADY STARTED]", "[GAME NOT YET STARTED]" and "[TAKEN]".
 */
@WebServlet("/multiplayer/*")
public class MultiplayerServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String NOT_STARTED = "[GAME NOT YET STARTED]";
    private static final String ALREADY_STARTED = "[GAME ALREADY STARTED]";
    private static final String TAKEN = "[TAKEN]";

    /**
     * How long after the second ROLL press both animations wait before starting,
     * so the first player's polling loop can learn the start time in time.
     */
    private static final long ROLL_GRACE_MS = 1200;

    /** One shared game: empty cells are null, {@code players} seats are taken (1 or 2). */
    private static final class Game {
        private final String[] board = new String[9];
        private int players;
        private boolean rollReadyX;
        private boolean rollReadyO;
        private long rollStartAtMillis;
    }

    private final Map<String, Game> games = new HashMap<>();

    private AppConfig config;

    @Override
    public void init() {
        config = AppConfig.load(getServletContext()::getInitParameter);
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        reply(req, resp, "");
    }

    @Override
    protected synchronized void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getPathInfo() == null ? "" : req.getPathInfo().substring(1);
        String key = req.getParameter("key");
        if (key == null || key.trim().isEmpty()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "key is required");
            return;
        }

        switch (action) {
            case "createGame":
                reply(req, resp, createGame(key));
                break;
            case "check":
                reply(req, resp, Boolean.toString(started(key)));
                break;
            case "board":
                reply(req, resp, board(key));
                break;
            case "move":
                reply(req, resp, move(req, key));
                break;
            case "roll":
                reply(req, resp, roll(req, key));
                break;
            case "reset":
                games.remove(key);
                reply(req, resp, "OK");
                break;
            default:
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "unknown action: " + action);
                break;
        }
    }

    /** First caller creates the game and gets X, the second gets O, later callers are refused. */
    private String createGame(String key) {
        Game game = games.get(key);
        if (game == null) {
            game = new Game();
            game.players = 1;
            games.put(key, game);
            return "X";
        }
        if (game.players == 1) {
            game.players = 2;
            return "O";
        }
        return ALREADY_STARTED;
    }

    private boolean started(String key) {
        Game game = games.get(key);
        return game != null && game.players >= 2;
    }

    /** The board as "X::O::::::": each tile followed by ":", row by row. */
    private String board(String key) {
        Game game = games.get(key);
        if (game == null || game.players < 2) return NOT_STARTED;
        StringBuilder out = new StringBuilder();
        for (String tile : game.board) {
            out.append(tile == null ? "" : tile).append(':');
        }
        return out.toString();
    }

    private String move(HttpServletRequest req, String key) throws ServletException {
        Game game = games.get(key);
        if (game == null || game.players < 2) return NOT_STARTED;

        String tile = req.getParameter("tile");
        if (!"X".equals(tile) && !"O".equals(tile)) {
            throw new ServletException("tile must be X or O");
        }
        int x = coordinate(req.getParameter("x"));
        int y = coordinate(req.getParameter("y"));
        int index = y * 3 + x;
        if (game.board[index] != null) return TAKEN;
        game.board[index] = tile;
        return "OK";
    }

    /**
     * Dice-roll synchronization. A caller announces "my player pressed ROLL" by
     * tile and polls until both have pressed; from then on every reply is
     * "GO:&lt;ms remaining&gt;" (computed here, so the players' clocks need not agree),
     * letting both animations start together. A rematch resets the game, which
     * clears these flags for the next round.
     */
    private String roll(HttpServletRequest req, String key) throws ServletException {
        Game game = games.get(key);
        if (game == null || game.players < 2) return NOT_STARTED;

        String tile = req.getParameter("tile");
        if ("X".equals(tile)) game.rollReadyX = true;
        else if ("O".equals(tile)) game.rollReadyO = true;
        else throw new ServletException("tile must be X or O");

        if (!game.rollReadyX || !game.rollReadyO) return "WAIT";
        long now = System.currentTimeMillis();
        if (game.rollStartAtMillis == 0) game.rollStartAtMillis = now + ROLL_GRACE_MS;
        return "GO:" + Math.max(0, game.rollStartAtMillis - now);
    }

    private static int coordinate(String value) throws ServletException {
        try {
            int n = Integer.parseInt(value);
            if (n < 0 || n > 2) throw new NumberFormatException();
            return n;
        } catch (NumberFormatException | NullPointerException e) {
            throw new ServletException("x and y must be 0, 1 or 2");
        }
    }

    private void reply(HttpServletRequest req, HttpServletResponse resp, String text) throws IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        String origin = req.getHeader("Origin");
        if (config.isOriginAllowed(origin)) {
            resp.setHeader("Access-Control-Allow-Origin", origin);
            resp.addHeader("Vary", "Origin");
        }
        resp.setHeader("Access-Control-Allow-Methods", "GET, OPTIONS");
        resp.getWriter().write(text);
    }
}
