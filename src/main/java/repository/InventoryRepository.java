package repository;

import model.Car;

import java.util.List;
import java.util.Optional;

/**
 * Abstraction over inventory storage (backed by HashMap in memory for now).
 */
public interface InventoryRepository {

    Optional<Car> findByVin(String vin);

    List<Car> findAll();

    List<Car> findAvailable();

    void add(Car car);

    /**
     * Replaces the existing record for the same VIN.
     * @param car updated car object
     * @return true if an existing car was updated, false if it was newly added
     */
    boolean upsert(Car car);

    boolean removeByVin(String vin);

    long count();
}
