package lab3.car.input;

import lab3.logging.Logger;

import java.io.IOException;
import java.nio.file.Path;

public interface CarReader {
    CarBatch read(Path path, Logger logger) throws IOException;
}
