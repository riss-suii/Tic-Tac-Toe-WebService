package com.svi.config;

import com.svi.constant.Messages;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Properties;
import java.util.Set;
import java.util.function.Function;

public final class AppConfig {

    public static final String HISTORY_PATH_KEY = "records.path";
    public static final String CORS_ORIGINS_KEY = "cors.allowed.origin";

    private static final String RESOURCE = "/application.properties";

    private final Path historyPath;
    private final Set<String> allowedOrigins;

    public AppConfig(Path historyPath, Set<String> allowedOrigins) {
        this.historyPath = historyPath;
        this.allowedOrigins = Collections.unmodifiableSet(new LinkedHashSet<>(allowedOrigins));
    }

    public static AppConfig load(Function<String, String> contextParams) {
        Properties defaults = loadDefaults();

        String history = resolve(HISTORY_PATH_KEY, contextParams, defaults);
        if (history == null || history.trim().isEmpty()) {
            throw new IllegalStateException(String.format(Messages.PROPERTY_NOT_CONFIGURED, HISTORY_PATH_KEY));
        }

        Set<String> origins = new LinkedHashSet<>();
        String originList = resolve(CORS_ORIGINS_KEY, contextParams, defaults);
        if (originList != null) {
            for (String origin : originList.split(",")) {
                String trimmed = origin.trim();
                if (!trimmed.isEmpty() && !"*".equals(trimmed)) {
                    origins.add(trimmed.replaceAll("/+$", ""));
                }
            }
        }
        return new AppConfig(resolveFolder(expand(history.trim())), origins);
    }

    public Path getHistoryPath() {
        return historyPath;
    }

    public Set<String> getAllowedOrigins() {
        return allowedOrigins;
    }

    public boolean isOriginAllowed(String origin) {
        return origin != null && allowedOrigins.contains(origin);
    }

    private static String resolve(String key, Function<String, String> contextParams, Properties defaults) {
        String value = System.getProperty(key);
        if (isBlank(value)) {
            value = System.getenv(key.replace('.', '_').replace('-', '_').toUpperCase());
        }
        if (isBlank(value) && contextParams != null) {
            value = contextParams.apply(key);
        }
        if (isBlank(value)) {
            value = defaults.getProperty(key);
        }
        return value;
    }

    private static Properties loadDefaults() {
        Properties properties = new Properties();
        try (InputStream in = AppConfig.class.getResourceAsStream(RESOURCE)) {
            if (in != null) {
                properties.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException(String.format(Messages.CANNOT_READ_RESOURCE, RESOURCE), e);
        }
        return properties;
    }

    static Path resolveFolder(String configured) {
        Path path = Paths.get(configured);
        if (!path.isAbsolute()) {
            String base = System.getProperty("com.sun.aas.instanceRoot", System.getProperty("user.dir"));
            path = Paths.get(base).resolve(path);
        }
        return path.normalize();
    }

    static String expand(String value) {
        StringBuilder out = new StringBuilder();
        int pos = 0;
        while (true) {
            int start = value.indexOf("${", pos);
            int end = start < 0 ? -1 : value.indexOf('}', start);
            if (end < 0) {
                out.append(value.substring(pos));
                return out.toString();
            }
            String name = value.substring(start + 2, end);
            String replacement = System.getProperty(name);
            out.append(value, pos, start).append(replacement != null ? replacement : value.substring(start, end + 1));
            pos = end + 1;
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
