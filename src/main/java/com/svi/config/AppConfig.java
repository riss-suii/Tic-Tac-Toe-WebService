package com.svi.config;

import java.nio.file.Path;
import java.nio.file.Paths;

public final class AppConfig {

    private static volatile String configuredPath;

    private AppConfig() {
    }

    public static void setConfiguredPath(String path) {
        configuredPath = path;
    }

    public static Path recordsDir() {
        String value = blankToNull(System.getProperty("tictactoe.records.dir"));
        if (value == null) value = blankToNull(System.getenv("TICTACTOE_RECORDS_DIR"));
        if (value == null) value = blankToNull(configuredPath);
        if (value == null) value = "records";
        return Paths.get(value).toAbsolutePath().normalize();
    }

    public static String corsOrigin() {
        String value = blankToNull(System.getProperty("tictactoe.cors.origin"));
        return value == null ? "*" : value;
    }

    private static String blankToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }
}
