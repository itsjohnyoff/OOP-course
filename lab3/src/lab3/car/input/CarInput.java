package lab3.car.input;

import lab3.car.Car;
import lab3.car.CarType;
import lab3.car.Passengers;
import lab3.logging.Logger;

import java.util.ArrayList;
import java.util.List;

final class CarInput {
    private final Logger logger;
    private final List<Car> cars = new ArrayList<>();
    private int rejected;

    CarInput(Logger logger) {
        this.logger = logger;
    }

    // both readers use the same checks before keeping a car
    void add(String source, String id, String type, String passengers, String dining, String consumption) {
        try {
            Car car = parse(id, type, passengers, dining, consumption);
            cars.add(car);
            logger.trace("Read car %: %, %, dining %, consumption %.",
                    car.id(), car.type(), car.passengers(), car.isDining(), car.consumption());
        } catch (InvalidCarException error) {
            reject(source, id, error);
        }
    }

    void reject(String source, String id, InvalidCarException error) {
        rejected++;
        logger.error("Car % (%): %", id == null ? "?" : id, source, error.getMessage());
    }

    CarBatch batch() {
        // return a copy so callers cannot change the list
        return new CarBatch(List.copyOf(cars), rejected);
    }

    private static Car parse(String id, String type, String passengers, String dining, String consumption)
            throws InvalidCarException {
        int carId = number(id, "id");
        if (carId < 1) {
            throw new InvalidCarException("id must be positive");
        }
        CarType carType;
        try {
            carType = CarType.valueOf(required(type, "type"));
        } catch (IllegalArgumentException error) {
            throw new InvalidCarException("unknown type " + type);
        }
        Passengers group;
        try {
            group = Passengers.valueOf(required(passengers, "passengers"));
        } catch (IllegalArgumentException error) {
            throw new InvalidCarException("unknown passengers " + passengers);
        }
        if (!"true".equals(dining) && !"false".equals(dining)) {
            throw new InvalidCarException("isDining must be true or false");
        }
        int amount = number(consumption, "consumption");
        if (amount < 0) {
            throw new InvalidCarException("consumption cannot be negative");
        }
        return new Car(carId, carType, group, Boolean.parseBoolean(dining), amount);
    }

    private static int number(String value, String field) throws InvalidCarException {
        try {
            return Integer.parseInt(required(value, field));
        } catch (NumberFormatException error) {
            throw new InvalidCarException(field + " must be an integer");
        }
    }

    private static String required(String value, String field) throws InvalidCarException {
        if (value == null || value.isBlank() || value.equals("null")) {
            throw new InvalidCarException(field + " is missing");
        }
        return value;
    }
}
