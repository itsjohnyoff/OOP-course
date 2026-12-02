package lab3.station;

import lab3.car.Car;
import lab3.config.Config;
import lab3.config.ConfigException;
import lab3.logging.Logger;
import lab3.logging.LoggerFactory;
import lab3.queue.CircularQueue;
import lab3.queue.LinkedQueue;
import lab3.queue.Queue;
import lab3.queue.StackQueue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StationFactory {
    private final Stats stats;
    private final LoggerFactory loggers;
    private final Logger logger;

    public StationFactory(Stats stats, LoggerFactory loggers) {
        this.stats = stats;
        this.loggers = loggers;
        this.logger = loggers.create("StationFactory");
    }

    public List<CarStation> build(Config config) {
        List<CarStation> stations = new ArrayList<>();
        for (Map.Entry<String, String> entry : config.entries().entrySet()) {
            if (!entry.getKey().startsWith("station.")) {
                continue;
            }
            String name = entry.getKey().substring("station.".length());
            try {
                stations.add(create(name, entry.getValue()));
            } catch (ConfigException error) {
                // skip this station and keep any that can still be used
                logger.error("Station %: %", name, error.getMessage());
            }
        }
        if (stations.isEmpty()) {
            throw new ConfigException("No usable stations in the config.");
        }
        return stations;
    }

    private CarStation create(String name, String line) {
        String[] fields = line.split("\\s+");
        if (name.isBlank() || fields.length < 3 || fields.length > 4) {
            throw new ConfigException("Expected a station name and fuel, restaurant, queue, [capacity].");
        }

        Logger stationLog = loggers.create(name);
        Refuelable fuel = switch (fields[0]) {
            case "ELECTRIC" -> new ElectricStation(stats, stationLog);
            case "GAS" -> new GasStation(stats, stationLog);
            default -> throw new ConfigException("Unknown fuel type " + fields[0]);
        };
        Dineable dining = switch (fields[1]) {
            case "PEOPLE" -> new PeopleDinner(stats, stationLog);
            case "ROBOTS" -> new RobotDinner(stats, stationLog);
            case "NONE" -> new NoDining();
            default -> throw new ConfigException("Unknown restaurant " + fields[1]);
        };
        // the config picks the queue and the station uses it through the interface
        Queue<Car> queue = switch (fields[2]) {
            case "circular" -> new CircularQueue<>(readCapacity(fields));
            case "linked", "stacks" -> {
                if (fields.length == 4 && !fields[3].equals("0")) {
                    throw new ConfigException(fields[2] + " queues do not take a capacity.");
                }
                if (fields[2].equals("linked")) {
                    yield new LinkedQueue<>();
                }
                yield new StackQueue<>();
            }
            default -> throw new ConfigException("Unknown queue type " + fields[2]);
        };
        logger.info("Built station %: %, %, % %.", name, fields[0], fields[1], fields[2],
                fields.length == 4 && fields[2].equals("circular") ? "(capacity " + fields[3] + ")" : "(unlimited)");
        return new CarStation(name, queue, fuel, dining, stationLog);
    }

    private int readCapacity(String[] fields) {
        if (fields.length != 4) {
            throw new ConfigException("Circular queue requires a capacity.");
        }
        try {
            int capacity = Integer.parseInt(fields[3]);
            if (capacity > 0) {
                return capacity;
            }
        } catch (NumberFormatException error) {
            throw new ConfigException("Circular queue capacity must be a positive integer.");
        }
        throw new ConfigException("Circular queue capacity must be a positive integer.");
    }
}
