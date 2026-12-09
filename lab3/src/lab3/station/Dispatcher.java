package lab3.station;

import lab3.car.Car;
import lab3.logging.Logger;

import java.util.List;

public class Dispatcher {
    private final List<CarStation> stations;
    private final int serveEvery;
    private final Logger logger;
    private int arrivals;

    public Dispatcher(List<CarStation> stations, int serveEvery, Logger logger) {
        this.stations = List.copyOf(stations);
        this.serveEvery = serveEvery;
        this.logger = logger;
    }

    public void dispatch(Car car) throws NoStationException {
        try {
            for (CarStation station : stations) {
                if (!station.canServe(car)) {
                    continue;
                }
                // a compatible station can still be too full to take the car
                if (station.isFull()) {
                    logger.warn("Station % is full for car %. Trying the next station.", station.name(), car.id());
                    continue;
                }
                station.addCar(car);
                return;
            }
            throw new NoStationException(car);
        } finally {
            // count this car even if no station could take it
            arrivals++;
            if (arrivals % serveEvery == 0) {
                finish();
            }
        }
    }

    public void finish() {
        for (CarStation station : stations) {
            station.serveCars();
        }
    }
}
