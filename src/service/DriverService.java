package service;

import model.Driver;
import model.Location;
import model.VehicleType;
import util.Validator;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DriverService {
    private final Map<Integer, Driver> drivers = new LinkedHashMap<>();
    private int nextId = 1;

    public Driver registerDriver(String name, Location location, VehicleType vehicleType) {
        Driver driver = new Driver(nextId, Validator.requireName(name), location, vehicleType);
        drivers.put(nextId++, driver);
        return driver;
    }

    public void updateAvailability(int driverId, boolean available) {
        getDriverById(driverId).setAvailable(available);
    }

    public void recordCompletedRide(int driverId) {
        getDriverById(driverId).incrementCompletedRides();
    }

    public List<Driver> getAvailableDrivers() {
        return drivers.values().stream()
                .filter(Driver::isAvailable)
                .toList();
    }

    public List<Driver> getAvailableDrivers(VehicleType vehicleType) {
        return getAvailableDrivers().stream()
                .filter(driver -> driver.getVehicleType() == vehicleType)
                .toList();
    }

    private Driver getDriverById(int driverId) {
        Driver driver = drivers.get(driverId);
        if (driver == null) {
            throw new IllegalArgumentException("Driver #" + driverId + " not found.");
        }
        return driver;
    }
}
