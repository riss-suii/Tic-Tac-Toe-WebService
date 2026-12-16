package com.svi.repository;

import com.svi.constant.Messages;
import com.svi.config.AppConfig;
import com.svi.exception.ApiException;
import com.svi.model.Move;
import com.svi.utils.FlatFileUtil;
import com.svi.utils.Patterns;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class FlatFileMoveRepository implements MoveRepository {
    private static final Logger LOG = Logger.getLogger(FlatFileMoveRepository.class.getName());
    private final AppConfig config;

    @Inject
    public FlatFileMoveRepository(AppConfig config) {
        this.config = config;
    }

    /** Required by CDI to create the client proxy. */
    protected FlatFileMoveRepository() {
        this.config = null;
    }

    private Path recordsPath() {
        return config.getHistoryPath();
    }

    /**
     * Appends the six-field move record to {@code <gameid>.txt} and adds the game id
     * to {@code <playerid>.txt} if it is not listed there yet.
     */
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
                throw new ApiException(500, Messages.UNABLE_TO_SAVE_MOVE, e);
            }
        }
    }

    @Override
    public List<String> findAllGameIds() {
        // Game files hold comma-separated move records.
        return listIds(line -> line.indexOf(',') >= 0);
    }

    @Override
    public List<String> findAllPlayerIds() {
        // Player files hold one game id per line.
        return listIds(FlatFileUtil::isUuid);
    }

    @Override
    public List<Move> findByGame(String gameId) {
        List<Move> moves = new ArrayList<>();
        for (String line : read(gameId)) {
            String[] fields = line.split(",", -1);
            if (fields.length == 6 && FlatFileUtil.isUuid(fields[0]) && FlatFileUtil.isUuid(fields[1])
                    && fields[3].matches(Patterns.SYMBOL) && fields[4].matches("[0-8]")) {
                moves.add(new Move(fields[0].toLowerCase(Locale.ROOT), fields[1].toLowerCase(Locale.ROOT),
                        fields[2], fields[3], Integer.parseInt(fields[4]), fields[5]));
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
            throw new ApiException(500, Messages.UNABLE_TO_READ_RECORDS, e);
        }
    }

    private List<String> listIds(Predicate<String> firstLineMatches) {
        if (!Files.isDirectory(recordsPath())) {
            return Collections.emptyList();
        }
        List<String> ids = new ArrayList<>();
        try (Stream<Path> files = Files.list(recordsPath())) {
            files.map(path -> path.getFileName().toString())
                    .filter(name -> name.endsWith(".txt"))
                    .map(name -> name.substring(0, name.length() - 4))
                    .filter(FlatFileUtil::isUuid)
                    .forEach(id -> {
                        List<String> lines = read(id);
                        if (!lines.isEmpty() && firstLineMatches.test(lines.get(0))) {
                            ids.add(id);
                        }
                    });
        } catch (IOException e) {
            throw new ApiException(500, Messages.UNABLE_TO_READ_RECORDS, e);
        }
        Collections.sort(ids);
        return ids;
    }
}
