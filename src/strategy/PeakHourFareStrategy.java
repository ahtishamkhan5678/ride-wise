package strategy;

import model.Ride;

/** Applies a surge on top of any other fare strategy (composition over inheritance). */
public class PeakHourFareStrategy implements FareStrategy {
    private static final double SURGE_MULTIPLIER = 1.5;

    private final FareStrategy baseStrategy;

    public PeakHourFareStrategy(FareStrategy baseStrategy) {
        this.baseStrategy = baseStrategy;
    }

    @Override
    public double calculateFare(Ride ride) {
        return baseStrategy.calculateFare(ride) * SURGE_MULTIPLIER;
    }
}
