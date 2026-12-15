package com.svi.utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public final class FlatFileUtil {

    public static final Object WRITE_LOCK = new Object();

    private FlatFileUtil() {
    }

    public static boolean isUuid(String value) {
        if (value == null) return false;
        try {
            return UUID.fromString(value).toString().equalsIgnoreCase(value);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static Path fileFor(Path dir, String uuid) {
        return dir.resolve(uuid.toLowerCase(Locale.ROOT) + ".txt");
    }

    public static Path find(Path dir, String id) {
        if (!isUuid(id)) return null;
        Path file = fileFor(dir, id);
        return Files.isRegularFile(file) ? file : null;
    }

    public static List<String> readLines(Path file) throws IOException {
        List<String> lines = new ArrayList<String>();
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) lines.add(trimmed);
        }
        return lines;
    }

    public static boolean isWritable(Path dir) {
        try {
            Files.createDirectories(dir);
            Files.delete(Files.createTempFile(dir, "health", ".tmp"));
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public static void appendLine(Path file, String line) throws IOException {
        Files.write(file, (line + "\n").getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}
