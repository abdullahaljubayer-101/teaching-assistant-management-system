package com.tams.tams;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * Reads settings from a .env file in the project root (the working directory).
 * Real environment variables take priority over the file.
 */
public final class Env {
    private static final Map<String, String> values = new HashMap<>();

    static {
        Path file = Paths.get(".env");
        if (Files.isReadable(file)) {
            try {
                for (String line : Files.readAllLines(file)) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) continue;

                    int eq = line.indexOf('=');
                    String key = line.substring(0, eq).trim();
                    String value = line.substring(eq + 1).trim();

                    if (value.length() > 1
                            && (value.startsWith("\"") || value.startsWith("'"))
                            && value.endsWith(value.substring(0, 1))) {
                        value = value.substring(1, value.length() - 1);
                    }
                    values.put(key, value);
                }
            } catch (IOException e) {
                System.err.println("Could not read .env: " + e.getMessage());
            }
        }
    }

    private Env() {
    }

    public static String get(String key) {
        return get(key, null);
    }

    public static String get(String key, String defaultValue) {
        String fromSystem = System.getenv(key);
        if (fromSystem != null) return fromSystem;
        return values.getOrDefault(key, defaultValue);
    }
}
