package model;

public class Driver {
    private final int id;
    private final String name;
    private final Location currentLocation;
    private final VehicleType vehicleType;
    private boolean available = true;
    private int completedRides = 0;

    public Driver(int id, String name, Location currentLocation, VehicleType vehicleType) {
        this.id = id;
        this.name = name;
        this.currentLocation = currentLocation;
        this.vehicleType = vehicleType;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Location getCurrentLocation() {
        return currentLocation;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public int getCompletedRides() {
        return completedRides;
    }

    public void incrementCompletedRides() {
        completedRides++;
    }

    /** Lets callers ask the driver directly instead of digging into its location. */
    public double distanceTo(Location location) {
        return currentLocation.distanceTo(location);
    }

    @Override
    public String toString() {
        return "Driver #" + id + " | " + name + " | " + vehicleType
                + " | location " + currentLocation
                + " | completed rides: " + completedRides;
    }
}
