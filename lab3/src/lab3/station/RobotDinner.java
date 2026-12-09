package lab3.station;

import lab3.car.Car;
import lab3.car.Passengers;
import lab3.logging.Logger;

public class RobotDinner implements Dineable {
    private final Stats stats;
    private final Logger logger;

    public RobotDinner(Stats stats, Logger logger) {
        this.stats = stats;
        this.logger = logger;
    }

    @Override
    public boolean accepts(Passengers passengers) {
        return passengers == Passengers.ROBOTS;
    }

    @Override
    public void serveDinner(Car car) {
        logger.info("Serving dinner to robots in car %.", car.id());
        stats.dined(car);
    }
}
