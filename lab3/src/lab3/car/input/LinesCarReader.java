package lab3.car.input;

import lab3.logging.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class LinesCarReader implements CarReader {
    @Override
    public CarBatch read(Path path, Logger logger) throws IOException {
        CarInput input = new CarInput(logger);
        try (var file = Files.newBufferedReader(path)) {
            String line;
            int lineNumber = 0;
            while ((line = file.readLine()) != null) {
                lineNumber++;
                line = line.strip();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                // read one line per car so a missing field only breaks that car
                String[] fields = line.split("\\s+");
                String source = "line " + lineNumber;
                if (fields.length != 5) {
                    input.reject(source, fields[0],
                            new InvalidCarException("expected 5 fields, got " + fields.length));
                    continue;
                }
                input.add(source, fields[0], fields[1], fields[2], fields[3], fields[4]);
            }
        }
        return input.batch();
    }
}
