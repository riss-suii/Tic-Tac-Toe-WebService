package com.svi.repository;

import com.svi.constant.Messages;
import com.svi.config.AppConfig;
import com.svi.exception.ApiException;
import com.svi.model.Move;
import com.svi.utils.FlatFileUtil;
import com.svi.utils.Patterns;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class FlatFileMoveRepository implements MoveRepository {
    private static final Logger LOG = Logger.getLogger(FlatFileMoveRepository.class.getName());
    private static final int MOVE_FIELD_COUNT = 6;
    private static final int GAME_ID_FIELD = 0;
    private static final int PLAYER_ID_FIELD = 1;
    private static final int PLAYER_NAME_FIELD = 2;
    private static final int SYMBOL_FIELD = 3;
    private static final int LOCATION_FIELD = 4;
    private static final int DATE_SAVE_FIELD = 5;
    private static final int SPLIT_KEEP_TRAILING_EMPTY = -1;
    private final AppConfig config;

    @Inject
    public FlatFileMoveRepository(AppConfig config) {
        this.config = config;
    }

    protected FlatFileMoveRepository() {
        this.config = null;
    }

    private Path recordsPath() {
        return config.getHistoryPath();
    }

    @Override
    public void save(Move move) {
        Path gameFile = FlatFileUtil.fileFor(recordsPath(), move.getGameId());
        Path playerFile = FlatFileUtil.fileFor(recordsPath(), move.getPlayerId());
        String record = String.join(",", move.getGameId(), move.getPlayerId(), move.getPlayerName(),
                move.getSymbol(), Integer.toString(move.getLocation()), move.getDateSave());
        synchronized (FlatFileUtil.WRITE_LOCK) {
            try {
                Files.createDirectories(recordsPath());
                FlatFileUtil.appendLine(gameFile, record);
                if (!findGameIdsByPlayer(move.getPlayerId()).contains(move.getGameId())) {
                    FlatFileUtil.appendLine(playerFile, move.getGameId());
                }
            } catch (IOException e) {
                throw new ApiException(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), Messages.UNABLE_TO_SAVE_MOVE, e);
            }
        }
    }

    @Override
    public List<Move> findByGame(String gameId) {
        List<Move> moves = new ArrayList<>();
        for (String line : read(gameId)) {
            String[] fields = line.split(",", SPLIT_KEEP_TRAILING_EMPTY);
            if (fields.length == MOVE_FIELD_COUNT && FlatFileUtil.isUuid(fields[GAME_ID_FIELD]) && FlatFileUtil.isUuid(fields[PLAYER_ID_FIELD])
                    && fields[SYMBOL_FIELD].matches(Patterns.SYMBOL) && fields[LOCATION_FIELD].matches(Patterns.LOCATION)) {
                moves.add(new Move(fields[GAME_ID_FIELD].toLowerCase(Locale.ROOT), fields[PLAYER_ID_FIELD].toLowerCase(Locale.ROOT),
                        fields[PLAYER_NAME_FIELD], fields[SYMBOL_FIELD], Integer.parseInt(fields[LOCATION_FIELD]), fields[DATE_SAVE_FIELD]));
            } else {
                LOG.log(Level.WARNING, "Skipping invalid move record for {0}", gameId);
            }
        }
        return moves;
    }

    @Override
    public List<String> findGameIdsByPlayer(String playerId) {
        List<String> gameIds = new ArrayList<>();
        for (String line : read(playerId)) {
            if (FlatFileUtil.isUuid(line)) {
                gameIds.add(line.toLowerCase(Locale.ROOT));
            }
        }
        return gameIds;
    }

    private List<String> read(String id) {
        Path file = FlatFileUtil.find(recordsPath(), id);
        if (file == null) {
            return Collections.emptyList();
        }
        try {
            return FlatFileUtil.readLines(file);
        } catch (IOException e) {
            throw new ApiException(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), Messages.UNABLE_TO_READ_RECORDS, e);
        }
    }
}
