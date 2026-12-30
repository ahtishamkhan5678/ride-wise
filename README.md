# RideWise – Modular Ride-Sharing System

A Java console application that registers riders and drivers, matches them using a
pluggable strategy, tracks each ride's status and calculates the fare.
Data is kept in memory and is lost when the program exits.

## Demo

[![RideWise terminal walkthrough](docs/demo.gif)](docs/demo.mp4)

[Watch the full-quality video](docs/demo.mp4) (2 min 6 sec, no sound)

## How to run

Requires **Java 17 or newer**. No external libraries.

```bash
git clone https://github.com/ahtishamkhan5678/ride-wise.git
cd ride-wise
javac -d out $(find src -name "*.java")
java -cp out Main
```

In IntelliJ IDEA, open the `ride-wise` folder and run `src/Main.java`.

## Folder structure

```
ride-wise/
├── README.md
├── docs/                         Demo GIF and video
└── src/
    ├── Main.java                 Console menu and wiring
    ├── model/                    Rider, Driver, Ride, FareReceipt, Location, RideStatus, VehicleType
    ├── service/                  RiderService, DriverService, RideService, FareCalculator
    ├── strategy/                 RideMatchingStrategy, FareStrategy and their implementations
    └── util/                     ConsoleInput, Validator
```

## Using the app

At startup you choose a matching strategy and a fare strategy. Then the menu appears:

| Option | What it does |
|---|---|
| 1. Add Rider | Registers a rider with a name and location |
| 2. Add Driver | Registers a driver with a name, location and vehicle type |
| 3. View Available Drivers | Lists drivers who are free |
| 4. Request Ride | Finds a driver, then asks you to confirm (`n` cancels the ride) |
| 5. Complete Ride | Completes the ride, frees the driver and prints the receipt |
| 6. View Rides | Lists all rides with their status |
| 7. Exit | Closes the app |

IDs are generated automatically. Invalid input shows an error and returns to the menu.

## Ride status

```
REQUESTED ──> ASSIGNED ──> COMPLETED
    │             │
    └─────────────┴──────> CANCELLED
```

A ride is cancelled when no suitable driver is free, or when the user declines it.
`Ride` rejects invalid changes, such as completing the same ride twice.

## Strategies

| Type | Implementation | Rule |
|---|---|---|
| Matching | `NearestDriverStrategy` | Driver closest to the rider |
| Matching | `LeastActiveDriverStrategy` | Driver with the fewest completed rides |
| Fare | `DefaultFareStrategy` | Rs. 30 + distance × rate (BIKE 8, AUTO 12, CAR 18 per km) |
| Fare | `PeakHourFareStrategy` | Another fare strategy × 1.5 |

Example: a 10 km CAR ride costs 30 + 10 × 18 = **Rs. 210**, or **Rs. 315** at peak hour.
Peak pricing applies when it is selected at startup; it does not check the clock.

**To add a new strategy**, implement `RideMatchingStrategy` or `FareStrategy` and select it
in `Main`. `RideService` does not change.

## Class diagram

```mermaid
classDiagram
    Main --> RiderService
    Main --> DriverService
    Main --> RideService
    RideService --> RiderService
    RideService --> DriverService
    RideService --> RideMatchingStrategy
    RideService --> FareCalculator
    FareCalculator --> FareStrategy
    RideMatchingStrategy <|.. NearestDriverStrategy
    RideMatchingStrategy <|.. LeastActiveDriverStrategy
    FareStrategy <|.. DefaultFareStrategy
    FareStrategy <|.. PeakHourFareStrategy
    PeakHourFareStrategy o-- FareStrategy
    Ride --> Rider
    Ride --> Driver
    Ride --> RideStatus
    Ride --> VehicleType
    Driver --> VehicleType
    FareCalculator ..> FareReceipt
    class RideMatchingStrategy {
        <<interface>>
        +findDriver(Rider, List~Driver~) Driver
    }
    class FareStrategy {
        <<interface>>
        +calculateFare(Ride) double
    }
```

## Design principles

| Principle | Where it is applied |
|---|---|
| SRP | Each service has one job; `FareCalculator` only produces receipts |
| OCP | New matching or pricing rules are new classes, not edits to `RideService` |
| LSP | Any strategy can replace another of the same type |
| ISP | Each strategy interface has a single method |
| DIP | `RideService` receives strategy interfaces through its constructor |
| DRY | Driver filtering and allocation each live in one place |
| KISS / YAGNI | Plain classes and in-memory maps; no database or framework |
| Law of Demeter | For example, `driver.distanceTo(location)` instead of reaching into the driver's location |
| Composition over inheritance | `PeakHourFareStrategy` wraps another `FareStrategy` |
