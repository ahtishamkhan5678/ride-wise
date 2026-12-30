package model;

/** A point on a simple 2D city map, measured in kilometres. */
public record Location(double x, double y) {

    public Location {
        if (!Double.isFinite(x) || !Double.isFinite(y)) {
            throw new IllegalArgumentException("Location coordinates must be valid numbers.");
        }
    }

    public double distanceTo(Location other) {
        return Math.hypot(x - other.x, y - other.y);
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
}
