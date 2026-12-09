package lab3.app;

import com.google.gson.JsonParser;

import lab3.car.Car;
import lab3.car.CarType;
import lab3.car.Passengers;
import lab3.car.input.CarBatch;
import lab3.car.input.JsonCarReader;
import lab3.logging.AsyncSink;
import lab3.logging.JsonFormatter;
import lab3.logging.LogLevel;
import lab3.logging.Logger;
import lab3.logging.MultiSink;
import lab3.logging.PatternFormatter;
import lab3.logging.Sink;
import lab3.queue.CircularQueue;
import lab3.queue.LinkedQueue;
import lab3.queue.Queue;
import lab3.queue.QueueFullException;
import lab3.queue.StackQueue;
import lab3.station.CarStation;
import lab3.station.Dispatcher;
import lab3.station.ElectricStation;
import lab3.station.GasStation;
import lab3.station.NoDining;
import lab3.station.NoStationException;
import lab3.station.PeopleDinner;
import lab3.station.RobotDinner;
import lab3.station.Stats;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class LabChecks {
    public static void main(String[] args) throws NoStationException, IOException {
        checkQueue(new CircularQueue<>(2));
        checkQueue(new LinkedQueue<>());
        checkQueue(new StackQueue<>());
        checkFullQueue();
        checkStations();
        checkLogger();
        checkJsonReader();
        System.out.println("Lab checks passed.");
    }

    private static void checkQueue(Queue<Integer> queue) {
        check(queue.dequeue() == null, "empty queue");
        queue.enqueue(10);
        queue.enqueue(20);
        check(queue.size() == 2 && queue.dequeue() == 10, "FIFO start");
        queue.enqueue(30);
        check(queue.dequeue() == 20 && queue.dequeue() == 30 && queue.isEmpty(), "FIFO after adding");
        queue.enqueue(40);
        check(queue.dequeue() == 40, "reuse after emptying");
    }

    private static void checkFullQueue() {
        Queue<String> queue = new CircularQueue<>(1);
        queue.enqueue("first");
        check(queue.isFull(), "circular queue reports full");
        try {
            queue.enqueue("second");
            throw new AssertionError("full queue accepted a second item");
        } catch (QueueFullException expected) {
            check("first".equals(queue.dequeue()), "full queue keeps the first item");
        }
    }

    private static void checkStations() throws NoStationException {
        Stats stats = new Stats();
        Logger logger = new Logger("Check", LogLevel.ERROR, new PatternFormatter(), line -> { });
        CarStation express = new CarStation("express", new CircularQueue<>(1),
                new GasStation(stats, logger), new NoDining(), logger);
        CarStation east = new CarStation("east", new LinkedQueue<>(),
                new GasStation(stats, logger), new PeopleDinner(stats, logger), logger);
        CarStation north = new CarStation("north", new StackQueue<>(),
                new ElectricStation(stats, logger), new RobotDinner(stats, logger), logger);

        Dispatcher dispatcher = new Dispatcher(List.of(express, east, north), 5, logger);
        dispatcher.dispatch(new Car(1, CarType.GAS, Passengers.PEOPLE, false, 15));
        // the first station is full so this car should go to the next one
        dispatcher.dispatch(new Car(2, CarType.GAS, Passengers.PEOPLE, false, 20));
        dispatcher.dispatch(new Car(3, CarType.GAS, Passengers.PEOPLE, true, 30));
        dispatcher.dispatch(new Car(4, CarType.ELECTRIC, Passengers.ROBOTS, true, 24));
        check(express.isFull(), "express has the first car waiting");
        dispatcher.finish();

        var summary = stats.summary(null, 0, 0);
        check(summary.get("SERVED").equals(4), "all cars served");
        check(summary.get("GAS").equals(3), "gas count from two stations");
        check(summary.get("DINING").equals(2), "people and robot dinners");

        try {
            dispatcher.dispatch(new Car(5, CarType.ELECTRIC, Passengers.PEOPLE, true, 22));
            throw new AssertionError("wrong station accepted the car");
        } catch (NoStationException expected) {
            check(expected.getMessage().contains("car 5"), "unserved car log reason");
        }
    }

    private static void checkLogger() {
        List<String> primary = new ArrayList<>();
        List<String> second = new ArrayList<>();
        try (AsyncSink async = new AsyncSink(second::add)) {
            Sink sink = new MultiSink(List.of(primary::add, async));
            Logger logger = new Logger("Check", LogLevel.INFO, new JsonFormatter(), sink);
            logger.trace("Hidden");
            logger.info("Quoted % with newline\nand a slash \\", "\"text\"");
            logger.warn("Second");
        }
        check(primary.size() == 2, "minimum level filters TRACE");
        check(primary.equals(second), "both sinks got the same lines in order");
        String message = JsonParser.parseString(primary.getFirst()).getAsJsonObject()
                .get("message").getAsString();
        check(message.equals("Quoted \"text\" with newline\nand a slash \\"), "JSON escapes special characters");
    }

    private static void checkJsonReader() throws IOException {
        Path file = Files.createTempFile("lab3-cars-", ".json");
        JsonCarReader reader = new JsonCarReader();
        Logger logger = new Logger("Check", LogLevel.ERROR, new PatternFormatter(), line -> { });
        String cars = """
                [
                  {"id":1,"type":"GAS","passengers":"PEOPLE","isDining":false,"consumption":15},
                  {"id":2,"type":"GAS","passengers":null,"isDining":false,"consumption":15}
                ]
                """;
        try {
            for (String valid : List.of(cars, "{\"cars\":" + cars + "}")) {
                Files.writeString(file, valid);
                CarBatch batch = reader.read(file, logger);
                check(batch.cars().size() == 1 && batch.rejected() == 1,
                        "reader keeps valid cars and counts bad records");
            }
            for (String malformed : List.of("[{id:1}]", cars + " true")) {
                Files.writeString(file, malformed);
                try {
                    reader.read(file, logger);
                    throw new AssertionError("reader accepted malformed JSON");
                } catch (IOException expected) {
                    check(expected.getMessage().startsWith("Could not read JSON in "),
                            "reader reports malformed JSON");
                }
            }
        } finally {
            Files.deleteIfExists(file);
        }
    }

    private static void check(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError(label);
        }
    }
}
