package service;

import model.Location;
import model.Rider;
import util.Validator;

import java.util.LinkedHashMap;
import java.util.Map;

public class RiderService {
    private final Map<Integer, Rider> riders = new LinkedHashMap<>();
    private int nextId = 1;

    public Rider registerRider(String name, Location location) {
        Rider rider = new Rider(nextId, Validator.requireName(name), location);
        riders.put(nextId++, rider);
        return rider;
    }

    public Rider getRiderById(int riderId) {
        Rider rider = riders.get(riderId);
        if (rider == null) {
            throw new IllegalArgumentException("Rider #" + riderId + " not found.");
        }
        return rider;
    }
}
