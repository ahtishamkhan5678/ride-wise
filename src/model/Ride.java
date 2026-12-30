package model;

/** A ride protects its own lifecycle: REQUESTED -> ASSIGNED -> COMPLETED, or CANCELLED before completion. */
public class Ride {
    private final int id;
    private final Rider rider;
    private final VehicleType vehicleType;
    private final double distance;
    private Driver driver;
    private RideStatus status = RideStatus.REQUESTED;

    public Ride(int id, Rider rider, VehicleType vehicleType, double distance) {
        this.id = id;
        this.rider = rider;
        this.vehicleType = vehicleType;
        this.distance = distance;
    }

    public void assignDriver(Driver driver) {
        requireStatus(RideStatus.REQUESTED, "assigned a driver");
        this.driver = driver;
        this.status = RideStatus.ASSIGNED;
    }

    public void complete() {
        requireStatus(RideStatus.ASSIGNED, "completed");
        this.status = RideStatus.COMPLETED;
    }

    public void cancel() {
        if (status == RideStatus.COMPLETED || status == RideStatus.CANCELLED) {
            throw new IllegalStateException("Ride #" + id + " cannot be cancelled because it is " + status + ".");
        }
        this.status = RideStatus.CANCELLED;
    }

    private void requireStatus(RideStatus required, String action) {
        if (status != required) {
            throw new IllegalStateException("Ride #" + id + " cannot be " + action + " because it is " + status + ".");
        }
    }

    public int getId() {
        return id;
    }

    public Rider getRider() {
        return rider;
    }

    /** Returns null until a driver has been assigned. */
    public Driver getDriver() {
        return driver;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public double getDistance() {
        return distance;
    }

    public RideStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        String driverName = driver == null ? "none" : driver.getName();
        return "Ride #" + id + " | rider: " + rider.getName() + " | driver: " + driverName
                + " | " + vehicleType + " | " + distance + " km | " + status;
    }
}
