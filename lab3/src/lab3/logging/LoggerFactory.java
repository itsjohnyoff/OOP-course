package lab3.logging;

import lab3.config.Config;
import lab3.config.ConfigException;

import java.util.ArrayList;
import java.util.List;

public class LoggerFactory implements AutoCloseable {
    private final LogLevel minimum;
    private final Sink sink;
    private final Formatter formatter;
    private final AsyncSink asyncFile;

    public LoggerFactory(Config config) {
        List<String> defaults = new ArrayList<>();
        String level = read(config, defaults, "log.level", "INFO");
        try {
            minimum = LogLevel.valueOf(level);
        } catch (IllegalArgumentException error) {
            throw new ConfigException("Unknown log level " + level);
        }
        formatter = switch (read(config, defaults, "log.format", "pattern")) {
            case "pattern" -> new PatternFormatter(read(config, defaults, "log.pattern", "[%t] [%l] %n: %m"));
            case "json" -> new JsonFormatter();
            default -> throw new ConfigException("Unknown log format " + config.get("log.format"));
        };

        String[] targets = read(config, defaults, "log.sinks", "console").split(",", -1);
        boolean fileSelected = false;
        for (int i = 0; i < targets.length; i++) {
            targets[i] = targets[i].strip();
            switch (targets[i]) {
                case "console" -> { }
                case "file" -> {
                    if (fileSelected) {
                        throw new ConfigException("log.sinks lists file twice.");
                    }
                    fileSelected = true;
                }
                default -> throw new ConfigException("Unknown log sink '" + targets[i] + "'");
            }
        }
        String async = config.getOr("log.async", "false");
        if (!async.equals("true") && !async.equals("false")) {
            throw new ConfigException("log.async must be true or false.");
        }

        // check the sink names before opening a log file
        Sink file = fileSelected ? new FileSink(config.resolve(read(config, defaults, "log.file", "app.log"))) : null;
        asyncFile = file != null && async.equals("true") ? new AsyncSink(file) : null;
        List<Sink> sinks = new ArrayList<>();
        for (String target : targets) {
            sinks.add(target.equals("console") ? new ConsoleSink() : asyncFile != null ? asyncFile : file);
        }
        sink = sinks.size() == 1 ? sinks.getFirst() : new MultiSink(sinks);

        // show missing settings even when normal logging only shows errors
        Logger warnings = new Logger("Config", LogLevel.WARN, formatter, sink);
        try {
            for (String message : defaults) {
                warnings.warn("%", message);
            }
        } catch (RuntimeException error) {
            if (asyncFile != null) {
                try {
                    asyncFile.close();
                } catch (RuntimeException closeError) {
                    error.addSuppressed(closeError);
                }
            }
            throw error;
        }
    }

    public Logger create(String name) {
        // each logger has its own name and shares the formatter and sink
        return new Logger(name, minimum, formatter, sink);
    }

    private static String read(Config config, List<String> defaults, String key, String fallback) {
        String value = config.get(key);
        if (value == null) {
            defaults.add("Missing " + key + ", using " + fallback);
            return fallback;
        }
        return value;
    }

    @Override
    public void close() {
        if (asyncFile != null) {
            asyncFile.close();
        }
    }
}
