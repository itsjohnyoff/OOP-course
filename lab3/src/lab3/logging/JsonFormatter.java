package lab3.logging;

import com.google.gson.Gson;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class JsonFormatter implements Formatter {
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final Gson JSON = new Gson();

    @Override
    public String format(LogLevel level, String name, String message) {
        // let gson escape quotes and line breaks in the message
        return JSON.toJson(new Entry(LocalTime.now().format(CLOCK), level.name(), name, message));
    }

    private record Entry(String time, String level, String logger, String message) { }
}
