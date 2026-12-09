package lab3.app;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import lab3.car.Car;
import lab3.car.input.CarBatch;
import lab3.car.input.CarReader;
import lab3.car.input.JsonCarReader;
import lab3.car.input.LinesCarReader;
import lab3.config.Config;
import lab3.config.ConfigException;
import lab3.logging.Logger;
import lab3.logging.LoggerFactory;
import lab3.station.Dispatcher;
import lab3.station.NoStationException;
import lab3.station.StationFactory;
import lab3.station.Stats;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Locale;

public class Main {
    private static final Gson JSON = new GsonBuilder().serializeNulls().create();

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: Main <stations.conf>");
            System.exit(1);
        }
        try {
            run(Path.of(args[0]));
        } catch (NoSuchFileException error) {
            System.err.println("ERROR: File not found: " + error.getFile());
            System.exit(1);
        } catch (IOException | UncheckedIOException | ConfigException | InvalidPathException error) {
            System.err.println("ERROR: " + error.getMessage());
            System.exit(1);
        }
    }

    private static void run(Path path) throws IOException {
        Config config = Config.load(path);
        // closing the factory waits for any logs still in the queue
        try (LoggerFactory loggers = new LoggerFactory(config)) {
            // all stations use the same totals
            Stats stats = new Stats();
            Logger logger = loggers.create("Dispatcher");
            int serveEvery = readInteger(config.getOr("serve.every", "5"), "serve.every");
            if (serveEvery <= 0) {
                throw new ConfigException("serve.every must be positive.");
            }

            String input = config.get("input");
            if (input == null || input.isBlank()) {
                throw new ConfigException("Missing input file. Set input = cars.txt or cars.json.");
            }
            CarReader reader = selectReader(input);
            Dispatcher dispatcher = new Dispatcher(new StationFactory(stats, loggers).build(config),
                    serveEvery, logger);
            Path inputPath = config.resolve(input);
            CarBatch batch = reader.read(inputPath, loggers.create("CarReader"));
            BigInteger seed = readSeed(config.get("seed"), inputPath, logger);

            int unserved = 0;
            for (Car car : batch.cars()) {
                try {
                    dispatcher.dispatch(car);
                } catch (NoStationException error) {
                    // this car was valid but no station could take it
                    unserved++;
                    logger.error("%", error.getMessage());
                }
            }
            // serve the cars left after the last full group
            dispatcher.finish();
            String summary = JSON.toJson(stats.summary(seed, batch.rejected(), unserved));
            logger.info("Final stats: %", summary);
            System.out.println(summary);
        }
    }

    private static CarReader selectReader(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".txt")) {
            return new LinesCarReader();
        }
        if (lower.endsWith(".json")) {
            return new JsonCarReader();
        }
        throw new ConfigException("Input must be a .txt or .json file.");
    }

    private static BigInteger readSeed(String configuredSeed, Path input, Logger logger) {
        if (configuredSeed != null) {
            try {
                return new BigInteger(configuredSeed);
            } catch (NumberFormatException error) {
                throw new ConfigException("seed must be an integer.");
            }
        }
        Path reference = input.resolveSibling("stats.json");
        if (Files.notExists(reference)) {
            return null;
        }

        // read only the seed from the generator stats file
        try (var file = Files.newBufferedReader(reference)) {
            JsonElement data = JsonParser.parseReader(file);
            if (data.isJsonObject()) {
                JsonElement seed = data.getAsJsonObject().get("SEED");
                if (seed != null && seed.isJsonPrimitive() && seed.getAsJsonPrimitive().isNumber()) {
                    return new BigInteger(seed.getAsString());
                }
            }
        } catch (IOException | JsonParseException | NumberFormatException error) {
            logger.warn("Could not read the seed from %.", reference);
        }
        return null;
    }

    private static int readInteger(String value, String key) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException error) {
            throw new ConfigException(key + " must be an integer.");
        }
    }
}
