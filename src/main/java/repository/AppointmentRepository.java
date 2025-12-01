package repository;

import model.Appointment;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Abstraction over appointment storage (test drives, etc.).
 */
public interface AppointmentRepository {

    void add(Appointment appointment);

    List<Appointment> findAll();

    List<Appointment> findByVin(String vin);

    /**
     * Returns appointments that overlap with the given time range
     * (inclusive of boundaries).
     */
    List<Appointment> findByTimeRange(LocalDateTime from, LocalDateTime to);

    void clear();
}
