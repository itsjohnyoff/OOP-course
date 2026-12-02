package lab3.logging;

public interface Formatter {
    String format(LogLevel level, String name, String message);
}
