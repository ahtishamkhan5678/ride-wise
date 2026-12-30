package service;

import model.FareReceipt;
import model.Ride;
import strategy.FareStrategy;

import java.time.LocalDateTime;

/** Turns a ride into a receipt; the pricing rule itself lives in the FareStrategy. */
public class FareCalculator {
    private final FareStrategy fareStrategy;

    public FareCalculator(FareStrategy fareStrategy) {
        this.fareStrategy = fareStrategy;
    }

    public FareReceipt generateReceipt(Ride ride) {
        return new FareReceipt(ride.getId(), fareStrategy.calculateFare(ride), LocalDateTime.now());
    }
}
