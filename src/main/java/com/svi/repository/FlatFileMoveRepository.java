package com.svi.repository;

import com.svi.constant.Messages;
import com.svi.config.AppConfig;
import com.svi.exception.ApiException;
import com.svi.model.Move;
import com.svi.utils.FlatFileUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class FlatFileMoveRepository implements MoveRepository {
    private static final Logger LOG = Logger.getLogger(FlatFileMoveRepository.class.getName());
    @Inject
    private AppConfig config;

    private Path recordsPath() { return config.getHistoryPath(); }

    private Path gamesPath() { return recordsPath().resolve("games"); }

    private Path playersPath() { return recordsPath().resolve("players"); }

    @Override
    public void save(Move move) {
        Path gameFile = FlatFileUtil.fileFor(gamesPath(), move.getGameId());
        Path playerFile = FlatFileUtil.fileFor(playersPath(), move.getPlayerId());
        String line = String.join(",", move.getGameId(), move.getPlayerId(), move.getSymbol(),
                Integer.toString(move.getLocation()), move.getDateSave());
        synchronized (FlatFileUtil.WRITE_LOCK) {
            try {
                Files.createDirectories(gamesPath());
                Files.createDirectories(playersPath());
                FlatFileUtil.appendLine(gameFile, line);
                FlatFileUtil.appendLine(playerFile, line);
            } catch (IOException e) {
                throw new ApiException(500, Messages.UNABLE_TO_SAVE_MOVE, e);
            }
        }
    }

    @Override
    public List<String> findAllGameIds() {
        return listIds(gamesPath());
    }

    @Override
    public List<String> findAllPlayerIds() {
        return listIds(playersPath());
    }

    private List<String> listIds(Path dir) {
        if (!Files.isDirectory(dir)) return Collections.emptyList();
        List<String> ids = new ArrayList<>();
        try (java.util.stream.Stream<Path> files = Files.list(dir)) {
            files.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".txt"))
                    .forEach(path -> {
                        String id = path.getFileName().toString();
                        id = id.substring(0, id.length() - 4);
                        if (FlatFileUtil.isUuid(id)) ids.add(id.toLowerCase(java.util.Locale.ROOT));
                    });
        } catch (IOException e) {
            throw new ApiException(500, Messages.UNABLE_TO_READ_RECORDS, e);
        }
        Collections.sort(ids);
        return ids;
    }

    @Override
    public List<Move> findByGame(String gameId) {
        Path file = FlatFileUtil.find(gamesPath(), gameId);
        return file == null ? Collections.emptyList() : readMoves(file);
    }

    @Override
    public List<Move> findByPlayer(String playerId) {
        Path file = FlatFileUtil.find(playersPath(), playerId);
        return file == null ? Collections.emptyList() : readMoves(file);
    }

    private List<Move> readMoves(Path file) {
        List<Move> moves = new ArrayList<>();
        try {
            for (String line : FlatFileUtil.readLines(file)) {
                String[] fields = line.split(",", -1);
                if (fields.length != 5 || !FlatFileUtil.isUuid(fields[0]) ||
                        !FlatFileUtil.isUuid(fields[1]) ||
                        !("X".equals(fields[2]) || "O".equals(fields[2]))) {
                    LOG.log(Level.WARNING, "Skipping invalid move record in {0}", file);
                    continue;
                }
                try {
                    int location = Integer.parseInt(fields[3]);
                    if (location < 0 || location > 8) throw new NumberFormatException();
                    moves.add(new Move(fields[0].toLowerCase(java.util.Locale.ROOT), fields[1].toLowerCase(java.util.Locale.ROOT), fields[2], location, fields[4]));
                } catch (NumberFormatException e) {
                    LOG.log(Level.WARNING, "Skipping invalid move record in {0}", file);
                }
            }
        } catch (IOException e) {
            throw new ApiException(500, Messages.UNABLE_TO_READ_GAME_RECORD, e);
        }
        return moves;
    }
}
