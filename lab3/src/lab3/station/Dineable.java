package lab3.station;

import lab3.car.Car;
import lab3.car.Passengers;

public interface Dineable {
    boolean accepts(Passengers passengers);

    void serveDinner(Car car);
}
