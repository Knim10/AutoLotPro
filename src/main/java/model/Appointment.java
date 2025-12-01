package model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Appointment {
    private final String id;
    private final String vin;
    private final Customer customer;
    private final AppointmentType type;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;

    public Appointment(String id, String vin, Customer customer,
                       AppointmentType type,
                       LocalDateTime startTime, LocalDateTime endTime) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Appointment id must not be null or blank");
        }
        if (vin == null || vin.isBlank()) {
            throw new IllegalArgumentException("VIN must not be null or blank");
        }
        this.id = id;
        this.vin = vin;
        this.customer = customer;
        this.type = type;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public String getId() {
        return id;
    }

    public String getVin() {
        return vin;
    }

    public Customer getCustomer() {
        return customer;
    }

    public AppointmentType getType() {
        return type;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Appointment)) return false;
        Appointment that = (Appointment) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
