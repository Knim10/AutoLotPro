package model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents a vehicle in the dealership inventory.
 * VIN is treated as the unique identifier.
 */
public class Car {
    private final String vin;
    private String make;
    private String model;
    private int year;
    private double price;
    private int mileage;
    private LocalDate dateAdded;
    private CarStatus status;

    public Car(String vin, String make, String model, int year,
               double price, int mileage, LocalDate dateAdded,
               CarStatus status) {
        if (vin == null || vin.isBlank()) {
            throw new IllegalArgumentException("VIN must not be null or blank");
        }
        this.vin = vin;
        this.make = make;
        this.model = model;
        this.year = year;
        this.price = price;
        this.mileage = mileage;
        this.dateAdded = dateAdded != null ? dateAdded : LocalDate.now();
        this.status = status != null ? status : CarStatus.AVAILABLE;
    }

    public String getVin() {
        return vin;
    }

    public String getMake() {
        return make;
    }

    public void setMake(String make) {
        this.make = make;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getMileage() {
        return mileage;
    }

    public void setMileage(int mileage) {
        this.mileage = mileage;
    }

    public LocalDate getDateAdded() {
        return dateAdded;
    }

    public void setDateAdded(LocalDate dateAdded) {
        this.dateAdded = dateAdded;
    }

    public CarStatus getStatus() {
        return status;
    }

    public void setStatus(CarStatus status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Car)) return false;
        Car car = (Car) o;
        return vin.equals(car.vin);
    }

    @Override
    public int hashCode() {
        return Objects.hash(vin);
    }

    @Override
    public String toString() {
        return "Car{" +
                "vin='" + vin + '\'' +
                ", make='" + make + '\'' +
                ", model='" + model + '\'' +
                ", year=" + year +
                ", price=" + price +
                ", mileage=" + mileage +
                ", status=" + status +
                '}';
    }
}
