import model.Driver;
import model.FareReceipt;
import model.Location;
import model.Ride;
import model.RideStatus;
import model.Rider;
import model.VehicleType;
import service.DriverService;
import service.RideService;
import service.RiderService;
import strategy.DefaultFareStrategy;
import strategy.FareStrategy;
import strategy.LeastActiveDriverStrategy;
import strategy.NearestDriverStrategy;
import strategy.PeakHourFareStrategy;
import strategy.RideMatchingStrategy;
import util.ConsoleInput;

import java.util.List;
import java.util.NoSuchElementException;

public class Main {
    private final ConsoleInput input;
    private final RiderService riderService;
    private final DriverService driverService;
    private final RideService rideService;

    public Main(ConsoleInput input, RiderService riderService,
                DriverService driverService, RideService rideService) {
        this.input = input;
        this.riderService = riderService;
        this.driverService = driverService;
        this.rideService = rideService;
    }

    /** The only place where concrete strategies are chosen and wired together. */
    public static void main(String[] args) {
        System.out.println("===== Welcome to RideWise =====");
        ConsoleInput input = new ConsoleInput();
        try {
            RiderService riderService = new RiderService();
            DriverService driverService = new DriverService();
            RideService rideService = new RideService(riderService, driverService,
                    chooseMatchingStrategy(input), chooseFareStrategy(input));

            new Main(input, riderService, driverService, rideService).run();
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Goodbye!");
        }
    }

    private static RideMatchingStrategy chooseMatchingStrategy(ConsoleInput input) {
        return input.isFirstChosen("\nDriver matching strategy:", "Nearest driver", "Least active driver")
                ? new NearestDriverStrategy()
                : new LeastActiveDriverStrategy();
    }

    private static FareStrategy chooseFareStrategy(ConsoleInput input) {
        FareStrategy defaultFare = new DefaultFareStrategy();
        return input.isFirstChosen("\nFare strategy:", "Default fare", "Peak hour fare (1.5x)")
                ? defaultFare
                : new PeakHourFareStrategy(defaultFare);
    }

    private void run() {
        boolean running = true;
        while (running) {
            printMenu();
            try {
                running = handleChoice(input.readInt("Choose an option: "));
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("""

                ----- RideWise Menu -----
                1. Add Rider
                2. Add Driver
                3. View Available Drivers
                4. Request Ride
                5. Complete Ride
                6. View Rides
                7. Exit""");
    }

    /** Returns false when the application should stop. */
    private boolean handleChoice(int choice) {
        switch (choice) {
            case 1 -> addRider();
            case 2 -> addDriver();
            case 3 -> viewAvailableDrivers();
            case 4 -> requestRide();
            case 5 -> completeRide();
            case 6 -> viewRides();
            case 7 -> {
                System.out.println("Thank you for using RideWise. Goodbye!");
                return false;
            }
            default -> System.out.println("Error: Please choose an option from 1 to 7.");
        }
        return true;
    }

    private void addRider() {
        String name = input.readText("Rider name: ");
        Rider rider = riderService.registerRider(name, readLocation());
        System.out.println("Added: " + rider);
    }

    private void addDriver() {
        String name = input.readText("Driver name: ");
        Location location = readLocation();
        Driver driver = driverService.registerDriver(name, location, readVehicleType());
        System.out.println("Added: " + driver);
    }

    private void viewAvailableDrivers() {
        printList(driverService.getAvailableDrivers(), "No drivers available.");
    }

    private void requestRide() {
        int riderId = input.readInt("Rider ID: ");
        VehicleType vehicleType = readVehicleType();
        double distance = input.readDouble("Trip distance (km): ");

        Ride ride = rideService.requestRide(riderId, vehicleType, distance);
        System.out.println(ride);
        if (ride.getStatus() == RideStatus.CANCELLED) {
            System.out.println("No " + vehicleType + " driver is available, so the ride was cancelled.");
            return;
        }
        if (input.readYesNo("Driver found. Confirm this ride?")) {
            System.out.println("Ride #" + ride.getId() + " confirmed.");
        } else {
            rideService.cancelRide(ride.getId());
            System.out.println("Ride #" + ride.getId() + " cancelled.");
        }
    }

    private void completeRide() {
        FareReceipt receipt = rideService.completeRide(input.readInt("Ride ID: "));
        System.out.println("Ride completed.");
        System.out.println(receipt);
    }

    private void viewRides() {
        printList(rideService.getAllRides(), "No rides yet.");
    }

    private Location readLocation() {
        double x = input.readDouble("Location X (km): ");
        double y = input.readDouble("Location Y (km): ");
        return new Location(x, y);
    }

    private VehicleType readVehicleType() {
        String text = input.readText("Vehicle type (BIKE, AUTO, CAR): ");
        try {
            return VehicleType.valueOf(text.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("'" + text + "' is not a valid vehicle type.");
        }
    }

    private void printList(List<?> items, String emptyMessage) {
        if (items.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }
        items.forEach(System.out::println);
    }
}
