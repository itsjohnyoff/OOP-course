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
                if (station.isFull()) {
                    logger.warn("Station % is full for car %. Trying the next station.", station.name(), car.id());
                    continue;
                }
                station.addCar(car);
                return;
            }
            throw new NoStationException(car);
        } finally {
            // Count every valid arrival, even one that could not join a queue.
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
