package strategy;

import model.Driver;
import model.Rider;

import java.util.List;

public interface RideMatchingStrategy {

    /** Picks one of the given eligible drivers, or returns null when the list is empty. */
    Driver findDriver(Rider rider, List<Driver> drivers);
}
