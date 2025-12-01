package sort;

import model.Car;
import model.CarStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for generic merge sort and Car inventory sorting helpers.
 */
public class MergeSortAndCarInventorySorterTest {

    @Test
    void mergeSort_onIntegers_shouldSortAscending() {
        List<Integer> input = Arrays.asList(5, 1, 4, 2, 3);

        List<Integer> sorted = MergeSort.mergeSort(input, Integer::compareTo);

        assertEquals(Arrays.asList(1, 2, 3, 4, 5), sorted);
        // original list should be unchanged
        assertEquals(Arrays.asList(5, 1, 4, 2, 3), input);
    }

    @Test
    void mergeSort_shouldBeStableForEqualKeys() {
        // All same price, but different VINs and models.
        Car c1 = new Car("VIN1", "BrandA", "Model1", 2020,
                20000.0, 30000, LocalDate.now(), CarStatus.AVAILABLE);
        Car c2 = new Car("VIN2", "BrandB", "Model2", 2020,
                20000.0, 20000, LocalDate.now(), CarStatus.AVAILABLE);
        Car c3 = new Car("VIN3", "BrandC", "Model3", 2020,
                20000.0, 10000, LocalDate.now(), CarStatus.AVAILABLE);

        List<Car> input = Arrays.asList(c1, c2, c3);

        // sort by price (all equal)
        List<Car> sorted = CarInventorySorter.sortByPriceAscending(input);

        // Stable: order should remain VIN1, VIN2, VIN3
        assertEquals("VIN1", sorted.get(0).getVin());
        assertEquals("VIN2", sorted.get(1).getVin());
        assertEquals("VIN3", sorted.get(2).getVin());
    }

    @Test
    void sortByPriceAscending_shouldOrderByPrice() {
        Car cheap = new Car("C", "Brand", "Cheap", 2019,
                9000.0, 50000, LocalDate.now().minusDays(30), CarStatus.AVAILABLE);
        Car mid = new Car("M", "Brand", "Mid", 2020,
                15000.0, 30000, LocalDate.now().minusDays(20), CarStatus.AVAILABLE);
        Car expensive = new Car("E", "Brand", "Expensive", 2021,
                30000.0, 10000, LocalDate.now().minusDays(10), CarStatus.AVAILABLE);

        List<Car> input = Arrays.asList(mid, expensive, cheap);

        List<Car> sorted = CarInventorySorter.sortByPriceAscending(input);

        assertEquals("C", sorted.get(0).getVin());
        assertEquals("M", sorted.get(1).getVin());
        assertEquals("E", sorted.get(2).getVin());
    }

    @Test
    void sortByMileageDescending_shouldOrderByMileageHighToLow() {
        Car lowMiles = new Car("L", "Brand", "Low", 2020,
                20000.0, 10000, LocalDate.now(), CarStatus.AVAILABLE);
        Car midMiles = new Car("M", "Brand", "Mid", 2020,
                20000.0, 30000, LocalDate.now(), CarStatus.AVAILABLE);
        Car highMiles = new Car("H", "Brand", "High", 2020,
                20000.0, 80000, LocalDate.now(), CarStatus.AVAILABLE);

        List<Car> sorted = CarInventorySorter.sortByMileageDescending(
                Arrays.asList(lowMiles, midMiles, highMiles));

        assertEquals("H", sorted.get(0).getVin());
        assertEquals("M", sorted.get(1).getVin());
        assertEquals("L", sorted.get(2).getVin());
    }

    @Test
    void sortByDateAddedOldestFirst_shouldReturnOldestOnLotFirst() {
        LocalDate today = LocalDate.now();
        Car oldest = new Car("O", "Brand", "Old", 2020,
                20000.0, 40000, today.minusDays(60), CarStatus.AVAILABLE);
        Car middle = new Car("M", "Brand", "Mid", 2020,
                20000.0, 30000, today.minusDays(30), CarStatus.AVAILABLE);
        Car newest = new Car("N", "Brand", "New", 2020,
                20000.0, 20000, today.minusDays(5), CarStatus.AVAILABLE);

        List<Car> sorted = CarInventorySorter.sortByDateAddedOldestFirst(
                Arrays.asList(newest, middle, oldest));

        assertEquals("O", sorted.get(0).getVin());
        assertEquals("M", sorted.get(1).getVin());
        assertEquals("N", sorted.get(2).getVin());
    }
}
