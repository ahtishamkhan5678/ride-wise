package strategy;

import model.Driver;
import model.Rider;

import java.util.Comparator;
import java.util.List;

/** Picks the driver with the fewest completed rides, so work is shared fairly. */
public class LeastActiveDriverStrategy implements RideMatchingStrategy {

    @Override
    public Driver findDriver(Rider rider, List<Driver> drivers) {
        return drivers.stream()
                .min(Comparator.comparingInt(Driver::getCompletedRides))
                .orElse(null);
    }
}
