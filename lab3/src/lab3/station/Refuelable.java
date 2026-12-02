package lab3.station;

import lab3.car.Car;
import lab3.car.CarType;

public interface Refuelable {
    boolean accepts(CarType type);

    void refuel(Car car);
}
