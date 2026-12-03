import java.io.IOException;
import java.nio.file.Path;

public interface CarReader {
    CarBatch read(Path path, Logger logger) throws IOException;
}
