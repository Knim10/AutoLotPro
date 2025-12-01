package sort;

import model.Car;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

/**
 * Utility class offering various ways to sort Car inventory.
 * 
 * Notes:
 *   - All methods return a *new list*, never modifying the original.
 *   - Sorting is delegated to the project's custom MergeSort implementation
 *     to ensure stable, predictable ordering across all sort operations.
 */
public final class CarInventorySorter {

    private CarInventorySorter() {
        // Prevent instantiation — utility class only.
    }

    /** Sorts cars from lowest price to highest. */
    public static List<Car> sortByPriceAscending(List<Car> cars) {
        return MergeSort.mergeSort(cars, Comparator.comparingDouble(Car::getPrice));
    }

    /** Sorts cars from highest price to lowest. */
    public static List<Car> sortByPriceDescending(List<Car> cars) {
        return MergeSort.mergeSort(cars, Comparator.comparingDouble(Car::getPrice).reversed());
    }

    /** Sorts cars from lowest mileage to highest. */
    public static List<Car> sortByMileageAscending(List<Car> cars) {
        return MergeSort.mergeSort(cars, Comparator.comparingInt(Car::getMileage));
    }

    /** Sorts cars from highest mileage to lowest. */
    public static List<Car> sortByMileageDescending(List<Car> cars) {
        return MergeSort.mergeSort(cars, Comparator.comparingInt(Car::getMileage).reversed());
    }

    /**
     * Sorts cars by earliest date added first.
     * Useful for highlighting vehicles that have been in stock the longest.
     */
    public static List<Car> sortByDateAddedOldestFirst(List<Car> cars) {
        return MergeSort.mergeSort(cars, Comparator.comparing(Car::getDateAdded));
    }

    /**
     * Sorts cars by "days on lot," highest first.
     * 
     * Logic:
     *   - Compute days between dateAdded and today for each car.
     *   - Sort so vehicles with *more* days on the lot appear first.
     * 
     * This is commonly used to find "stale inventory" that may need
     * markdown or promotional attention.
     */
    public static List<Car> sortByDaysOnLotDescending(List<Car> cars) {
        LocalDate today = LocalDate.now();

        return MergeSort.mergeSort(cars,
                Comparator.comparingLong((Car c) ->
                        ChronoUnit.DAYS.between(c.getDateAdded(), today)
                ).reversed()
        );
    }
}
