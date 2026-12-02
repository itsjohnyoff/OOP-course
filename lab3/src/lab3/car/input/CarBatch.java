package lab3.car.input;

import lab3.car.Car;

import java.util.List;

public record CarBatch(List<Car> cars, int rejected) { }
