package service;

import model.Driver;
import model.FareReceipt;
import model.Ride;
import model.RideStatus;
import model.Rider;
import model.VehicleType;
import strategy.FareStrategy;
import strategy.RideMatchingStrategy;
import util.Validator;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RideService {
    private final RiderService riderService;
    private final DriverService driverService;
    private final RideMatchingStrategy matchingStrategy;
    private final FareCalculator fareCalculator;
    private final Map<Integer, Ride> rides = new LinkedHashMap<>();
    private int nextId = 1;

    public RideService(RiderService riderService, DriverService driverService,
                       RideMatchingStrategy matchingStrategy, FareStrategy fareStrategy) {
        this.riderService = riderService;
        this.driverService = driverService;
        this.matchingStrategy = matchingStrategy;
        this.fareCalculator = new FareCalculator(fareStrategy);
    }

    /** Returns an ASSIGNED ride, or a CANCELLED one when no suitable driver is available. */
    public Ride requestRide(int riderId, VehicleType vehicleType, double distance) {
        Rider rider = riderService.getRiderById(riderId);
        Validator.requirePositive(distance, "Distance");

        Ride ride = new Ride(nextId, rider, vehicleType, distance);
        rides.put(nextId++, ride);
        assignDriver(ride);
        return ride;
    }

    public FareReceipt completeRide(int rideId) {
        Ride ride = getRideById(rideId);
        ride.complete();

        Driver driver = ride.getDriver();
        driverService.recordCompletedRide(driver.getId());
        driverService.updateAvailability(driver.getId(), true);
        return fareCalculator.generateReceipt(ride);
    }

    public void cancelRide(int rideId) {
        Ride ride = getRideById(rideId);
        boolean driverWasAssigned = ride.getStatus() == RideStatus.ASSIGNED;
        ride.cancel();

        if (driverWasAssigned) {
            Driver driver = ride.getDriver();
            driverService.updateAvailability(driver.getId(), true);
        }
    }

    public List<Ride> getAllRides() {
        return List.copyOf(rides.values());
    }

    private void assignDriver(Ride ride) {
        List<Driver> candidates = driverService.getAvailableDrivers(ride.getVehicleType());
        Driver driver = matchingStrategy.findDriver(ride.getRider(), candidates);

        if (driver == null) {
            ride.cancel();
            return;
        }
        ride.assignDriver(driver);
        driverService.updateAvailability(driver.getId(), false);
    }

    private Ride getRideById(int rideId) {
        Ride ride = rides.get(rideId);
        if (ride == null) {
            throw new IllegalArgumentException("Ride #" + rideId + " not found.");
        }
        return ride;
    }
}
