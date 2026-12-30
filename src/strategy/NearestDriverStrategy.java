package strategy;

import model.Driver;
import model.Rider;

import java.util.Comparator;
import java.util.List;

/** Picks the driver closest to the rider. */
public class NearestDriverStrategy implements RideMatchingStrategy {

    @Override
    public Driver findDriver(Rider rider, List<Driver> drivers) {
        return drivers.stream()
                .min(Comparator.comparingDouble(driver -> driver.distanceTo(rider.getLocation())))
                .orElse(null);
    }
}
