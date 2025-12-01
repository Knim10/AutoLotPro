package repository;

import model.Car;
import model.CarStatus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Thread-safe, in-memory implementation of InventoryRepository.
 *
 * Key characteristics:
 *   • Uses a HashMap<String, Car> keyed by VIN for O(1) access.
 *   • All methods are synchronized since the GUI may call from different threads.
 *   • Returns defensive copies where appropriate.
 */
public class InMemoryInventoryRepository implements InventoryRepository {

    // Core storage: VIN → Car
    private final Map<String, Car> inventory = new HashMap<>();

    /**
     * Looks up a vehicle by VIN.
     * Returns Optional.empty() for null or missing VINs.
     */
    @Override
    public synchronized Optional<Car> findByVin(String vin) {
        if (vin == null) return Optional.empty();
        return Optional.ofNullable(inventory.get(vin));
    }

    /**
     * Returns a new list containing all cars in the repository.
     */
    @Override
    public synchronized List<Car> findAll() {
        return new ArrayList<>(inventory.values());
    }

    /**
     * Returns all vehicles with status AVAILABLE.
     * Does not include cars in service or sold.
     */
    @Override
    public synchronized List<Car> findAvailable() {
        List<Car> result = new ArrayList<>();
        for (Car car : inventory.values()) {
            if (car.getStatus() == CarStatus.AVAILABLE) {
                result.add(car);
            }
        }
        return result;
    }

    /**
     * Adds a new car to inventory.
     *
     * Rules:
     *   • Car cannot be null.
     *   • VIN must be unique — if VIN already exists, throws exception.
     */
    @Override
    public synchronized void add(Car car) {
        if (car == null) {
            throw new IllegalArgumentException("car must not be null");
        }
        String vin = car.getVin();
        if (inventory.containsKey(vin)) {
            throw new IllegalArgumentException("Car with VIN " + vin + " already exists");
        }
        inventory.put(vin, car);
    }

    /**
     * Inserts or updates a car.
     *
     * Behavior:
     *   • If the VIN already exists, replaces the existing entry.
     *   • If not, inserts the car as new.
     *
     * @return true if updated (VIN existed), false if inserted new.
     */
    @Override
    public synchronized boolean upsert(Car car) {
        if (car == null) {
            throw new IllegalArgumentException("car must not be null");
        }
        String vin = car.getVin();
        boolean existed = inventory.containsKey(vin);
        inventory.put(vin, car);
        return existed;
    }

    /**
     * Removes a vehicle by VIN.
     *
     * @return true if removed, false if VIN not found.
     */
    @Override
    public synchronized boolean removeByVin(String vin) {
        if (vin == null) return false;
        return inventory.remove(vin) != null;
    }

    /**
     * Returns the number of cars in inventory.
     */
    @Override
    public synchronized long count() {
        return inventory.size();
    }

    /**
     * Clears the entire inventory (used for testing or reset).
     */
    public synchronized void clear() {
        inventory.clear();
    }
}
