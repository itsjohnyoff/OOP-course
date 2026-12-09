package lab3.logging;

import java.util.Objects;

public class Logger {
    private final String name;
    private final LogLevel minimum;
    private final Formatter formatter;
    private final Sink sink;

    public Logger(String name, LogLevel minimum, Formatter formatter, Sink sink) {
        this.name = Objects.requireNonNull(name);
        this.minimum = Objects.requireNonNull(minimum);
        this.formatter = Objects.requireNonNull(formatter);
        this.sink = Objects.requireNonNull(sink);
    }

    public void log(LogLevel level, String message, Object... values) {
        // skip formatting when the level is too low
        if (minimum.allows(level)) {
            sink.write(formatter.format(level, name, expandMessage(message, values)));
        }
    }

    public void trace(String message, Object... values) {
        log(LogLevel.TRACE, message, values);
    }

    public void info(String message, Object... values) {
        log(LogLevel.INFO, message, values);
    }

    public void warn(String message, Object... values) {
        log(LogLevel.WARN, message, values);
    }

    public void error(String message, Object... values) {
        log(LogLevel.ERROR, message, values);
    }

    private static String expandMessage(String message, Object... values) {
        StringBuilder result = new StringBuilder();
        int valueIndex = 0;
        for (int i = 0; i < message.length(); i++) {
            char current = message.charAt(i);
            if (current != '%') {
                result.append(current);
            } else if (i + 1 < message.length() && message.charAt(i + 1) == '%') {
                // two percent signs print as one
                result.append('%');
                i++;
            } else if (valueIndex < values.length) {
                result.append(values[valueIndex++]);
            } else {
                result.append('%');
            }
        }
        return result.toString();
    }
}
