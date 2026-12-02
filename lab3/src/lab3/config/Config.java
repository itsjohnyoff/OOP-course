package lab3.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class Config {
    private final Path directory;
    private final Map<String, String> values;

    private Config(Path directory, Map<String, String> values) {
        this.directory = directory;
        this.values = Collections.unmodifiableMap(values);
    }

    public static Config load(Path path) throws IOException {
        Path absolute = path.toAbsolutePath().normalize();
        // keep the file order so the dispatcher tries the stations in that order
        Map<String, String> entries = new LinkedHashMap<>();
        try (var file = Files.newBufferedReader(absolute)) {
            String raw;
            int number = 0;
            while ((raw = file.readLine()) != null) {
                number++;
                String line = raw.strip();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                // split at the first equals sign so the value can contain one too
                int equals = line.indexOf('=');
                if (equals < 1 || line.substring(0, equals).isBlank()) {
                    throw new ConfigException("Config line " + number + ": expected key = value.");
                }
                String key = line.substring(0, equals).strip();
                if (entries.containsKey(key)) {
                    throw new ConfigException("Config line " + number + ": repeated key " + key);
                }
                entries.put(key, line.substring(equals + 1).strip());
            }
        }
        return new Config(absolute.getParent(), entries);
    }

    public String get(String key) {
        return values.get(key);
    }

    public String getOr(String key, String defaultValue) {
        return values.getOrDefault(key, defaultValue);
    }

    public Map<String, String> entries() {
        return values;
    }

    public Path resolve(String filename) {
        try {
            // look for relative paths next to the config file
            return directory.resolve(filename).normalize();
        } catch (InvalidPathException error) {
            throw new ConfigException("Invalid file path: " + filename);
        }
    }
}
