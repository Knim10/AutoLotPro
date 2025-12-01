package bootstrap;

import model.Car;
import model.CarStatus;
import repository.InventoryRepository;

import java.time.LocalDate;

/**
 * Seeds the repository with some demo data for testing and UI development.
 */
public class SampleDataLoader {

    public static void loadSampleInventory(InventoryRepository repo) {
        repo.add(new Car("1HGCM82633A004352", "Honda", "Accord", 2020,
                18950.0, 35000, LocalDate.now().minusDays(10), CarStatus.AVAILABLE));

        repo.add(new Car("3FA6P0H70HR123456", "Ford", "Fusion", 2018,
                14500.0, 52000, LocalDate.now().minusDays(30), CarStatus.AVAILABLE));

        repo.add(new Car("5YJ3E1EA7JF000001", "Tesla", "Model 3", 2021,
                32999.0, 12000, LocalDate.now().minusDays(5), CarStatus.PENDING));

        repo.add(new Car("1FTFW1EF1EKE12345", "Ford", "F-150", 2019,
                27999.0, 45000, LocalDate.now().minusDays(40), CarStatus.IN_SERVICE));
    }
}
