package lab3.station;

import lab3.car.Car;
import lab3.logging.Logger;
import lab3.queue.Queue;

public class CarStation {
    private final String name;
    private final Queue<Car> queue;
    private final Refuelable fuel;
    private final Dineable dining;
    private final Logger logger;

    public CarStation(String name, Queue<Car> queue, Refuelable fuel, Dineable dining, Logger logger) {
        this.name = name;
        this.queue = queue;
        this.fuel = fuel;
        this.dining = dining;
        this.logger = logger;
    }

    public String name() {
        return name;
    }

    public boolean canServe(Car car) {
        // only check the restaurant if the car needs dinner
        return fuel.accepts(car.type()) && (!car.isDining() || dining.accepts(car.passengers()));
    }

    public boolean isFull() {
        return queue.isFull();
    }

    public void addCar(Car car) {
        queue.enqueue(car);
        logger.trace("Car % joined station % (% waiting).", car.id(), name, queue.size());
    }

    public void serveCars() {
        int served = 0;
        while (!queue.isEmpty()) {
            Car car = queue.dequeue();
            if (car.isDining()) {
                dining.serveDinner(car);
            }
            fuel.refuel(car);
            served++;
        }
        if (served > 0) {
            logger.info("Station % served % cars.", name, served);
        }
    }
}
