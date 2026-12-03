public class NoStationException extends Exception {
    public NoStationException(Car car) {
        super("No station for car " + car.id() + " (" + car.type() + ", " + car.passengers()
                + (car.isDining() ? ", wants dinner)" : ", no dinner)"));
    }
}
