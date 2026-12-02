package lab3.station;

import lab3.car.Car;
import lab3.car.Passengers;

public class NoDining implements Dineable {
    @Override
    public boolean accepts(Passengers passengers) {
        return false;
    }

    @Override
    public void serveDinner(Car car) {
        // there is no restaurant at this station
    }
}
