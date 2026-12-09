package lab3.logging;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static java.nio.file.StandardOpenOption.APPEND;
import static java.nio.file.StandardOpenOption.CREATE;

public class FileSink implements Sink {
    private final Path path;

    public FileSink(Path path) {
        this.path = path;
        // check that the file can be opened before any cars are served
        append("");
    }

    @Override
    public void write(String line) {
        append(line + System.lineSeparator());
    }

    private void append(String text) {
        try {
            Files.writeString(path, text, CREATE, APPEND);
        } catch (IOException error) {
            throw new UncheckedIOException("Could not write log file " + path, error);
        }
    }
}
