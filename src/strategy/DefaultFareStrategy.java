package strategy;

import model.Ride;
import model.VehicleType;

/** Base fare plus a per-kilometre rate that depends on the vehicle type. */
public class DefaultFareStrategy implements FareStrategy {
    private static final double BASE_FARE = 30.0;

    @Override
    public double calculateFare(Ride ride) {
        return BASE_FARE + ride.getDistance() * ratePerKm(ride.getVehicleType());
    }

    private double ratePerKm(VehicleType vehicleType) {
        return switch (vehicleType) {
            case BIKE -> 8.0;
            case AUTO -> 12.0;
            case CAR -> 18.0;
        };
    }
}
