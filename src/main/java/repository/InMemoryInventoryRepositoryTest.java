package repository;

import bootstrap.SampleDataLoader;
import model.Car;
import model.CarStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Basic unit tests for CRUD operations and VIN lookups.
 */
public class InMemoryInventoryRepositoryTest {

    private InMemoryInventoryRepository repo;

    @BeforeEach
    void setUp() {
        repo = new InMemoryInventoryRepository();
    }

    @Test
    void addAndFindByVin_shouldReturnSameCar() {
        Car car = new Car("VIN123", "Toyota", "Camry", 2020,
                20000.0, 30000, LocalDate.now(), CarStatus.AVAILABLE);

        repo.add(car);

        Optional<Car> result = repo.findByVin("VIN123");
        assertTrue(result.isPresent(), "Car should be found by VIN");
        assertEquals("Toyota", result.get().getMake());
    }

    @Test
    void add_duplicateVin_shouldThrowException() {
        Car car1 = new Car("VIN123", "Toyota", "Camry", 2020,
                20000.0, 30000, LocalDate.now(), CarStatus.AVAILABLE);
        Car car2 = new Car("VIN123", "Honda", "Civic", 2019,
                15000.0, 40000, LocalDate.now(), CarStatus.AVAILABLE);

        repo.add(car1);
        assertThrows(IllegalArgumentException.class, () -> repo.add(car2));
    }

    @Test
    void removeByVin_shouldRemoveAndReturnTrue() {
        Car car = new Car("VIN123", "Toyota", "Camry", 2020,
                20000.0, 30000, LocalDate.now(), CarStatus.AVAILABLE);
        repo.add(car);

        boolean removed = repo.removeByVin("VIN123");

        assertTrue(removed);
        assertTrue(repo.findByVin("VIN123").isEmpty());
    }

    @Test
    void findAvailable_shouldOnlyReturnAvailableCars() {
        Car available = new Car("A1", "Honda", "Civic", 2021,
                22000.0, 15000, LocalDate.now(), CarStatus.AVAILABLE);
        Car sold = new Car("S1", "Ford", "Escape", 2019,
                18000.0, 40000, LocalDate.now(), CarStatus.SOLD);

        repo.add(available);
        repo.add(sold);

        var availableCars = repo.findAvailable();
        assertEquals(1, availableCars.size());
        assertEquals("A1", availableCars.get(0).getVin());
    }

    @Test
    void sampleDataLoader_shouldSeedMultipleCars() {
        SampleDataLoader.loadSampleInventory(repo);
        assertTrue(repo.count() >= 3, "Expected at least 3 cars after seeding sample data");
    }
}
