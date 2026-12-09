package lab3.station;

import lab3.car.Car;
import lab3.car.CarType;
import lab3.car.Passengers;

import java.math.BigInteger;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class Stats {
    private final EnumMap<CarType, Integer> fueled = new EnumMap<>(CarType.class);
    private final EnumMap<CarType, Long> consumption = new EnumMap<>(CarType.class);
    private final EnumMap<Passengers, Integer> travelers = new EnumMap<>(Passengers.class);
    private final EnumMap<Passengers, Integer> dining = new EnumMap<>(Passengers.class);
    private int served;
    private int dinners;

    public Stats() {
        for (CarType type : CarType.values()) {
            fueled.put(type, 0);
            consumption.put(type, 0L);
        }
        for (Passengers group : Passengers.values()) {
            travelers.put(group, 0);
            dining.put(group, 0);
        }
    }

    public void refueled(Car car) {
        served++;
        fueled.merge(car.type(), 1, Integer::sum);
        travelers.merge(car.passengers(), 1, Integer::sum);
        consumption.merge(car.type(), (long) car.consumption(), Long::sum);
    }

    public void dined(Car car) {
        dinners++;
        dining.merge(car.passengers(), 1, Integer::sum);
    }

    public Map<String, Object> summary(BigInteger seed, int rejected, int unserved) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("SEED", seed);
        // the total includes cars that never reached a station
        result.put("TOTAL", served + rejected + unserved);
        result.put("REJECTED", rejected);
        result.put("ELECTRIC", fueled.get(CarType.ELECTRIC));
        result.put("GAS", fueled.get(CarType.GAS));
        result.put("PEOPLE", travelers.get(Passengers.PEOPLE));
        result.put("ROBOTS", travelers.get(Passengers.ROBOTS));
        result.put("DINING", dinners);
        result.put("NOT_DINING", served - dinners);
        result.put("DINING_BY", dining);
        result.put("CONSUMPTION", consumption);
        result.put("SERVED", served);
        result.put("UNSERVED", unserved);
        return result;
    }
}
