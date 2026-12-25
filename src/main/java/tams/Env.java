package tams;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

// Reads settings from the .env file in the project folder. The file is optional.
public class Env {

    private static final Map<String, String> VALUES = read(Path.of(".env"));

    private static Map<String, String> read(Path file) {
        Map<String, String> values = new HashMap<>();

        if (!Files.isReadable(file))
            return values;

        try {
            for (String line : Files.readAllLines(file)) {
                String[] parts = line.split("=", 2);

                if (!line.startsWith("#") && parts.length == 2)
                    values.put(parts[0].strip(), parts[1].strip());
            }
        } catch (IOException e) {
            System.err.println("Could not read .env: " + e.getMessage());
        }

        return values;
    }

    // Gives the default value when the setting is missing or empty.
    public static String get(String key, String defaultValue) {
        String value = VALUES.getOrDefault(key, "");

        return value.isEmpty() ? defaultValue : value;
    }
}
