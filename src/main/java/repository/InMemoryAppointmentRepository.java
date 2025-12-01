package repository;

import model.Appointment;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Simple thread-safe, in-memory repository for Appointment objects.
 *
 * Notes:
 *   • Backed by an ArrayList (no DB).
 *   • All methods are synchronized to avoid race conditions in the GUI app.
 *   • Returns defensive copies so callers can't mutate internal storage.
 */
public class InMemoryAppointmentRepository implements AppointmentRepository {

    // Internal storage for appointments.
    // Access guarded by synchronized methods.
    private final List<Appointment> appointments = new ArrayList<>();

    /**
     * Adds an appointment to the repository.
     * Stores directly; does not check for duplicates.
     */
    @Override
    public synchronized void add(Appointment appointment) {
        if (appointment == null) {
            throw new IllegalArgumentException("appointment must not be null");
        }
        appointments.add(appointment);
    }

    /**
     * Returns a copy of all stored appointments.
     * Defensive copy ensures callers can't modify internal list.
     */
    @Override
    public synchronized List<Appointment> findAll() {
        return new ArrayList<>(appointments);
    }

    /**
     * Finds all appointments matching the specified VIN.
     * Uses a stream filter for clarity.
     */
    @Override
    public synchronized List<Appointment> findByVin(String vin) {
        if (vin == null) {
            return List.of();
        }
        return appointments.stream()
                .filter(a -> vin.equals(a.getVin()))
                .collect(Collectors.toList());
    }

    /**
     * Returns all appointments that overlap a given time range.
     *
     * Useful for conflict checks when scheduling.
     *
     * Overlap logic:
     *   Two intervals A and B overlap if:
     *       A.start < B.end  AND  A.end > B.start
     */
    @Override
    public synchronized List<Appointment> findByTimeRange(LocalDateTime from, LocalDateTime to) {
        if (from == null || to == null) {
            return List.of();
        }
        return appointments.stream()
                .filter(a -> overlaps(a.getStartTime(), a.getEndTime(), from, to))
                .collect(Collectors.toList());
    }

    /**
     * Clears all appointments.
     * Useful for resetting test data.
     */
    @Override
    public synchronized void clear() {
        appointments.clear();
    }

    /**
     * Returns true if two time intervals overlap.
     * Handles nulls by returning false (null indicates incomplete data).
     *
     * Interval A: [aStart, aEnd]
     * Interval B: [bStart, bEnd]
     *
     * Overlap occurs if:
     *     aStart < bEnd  AND  aEnd > bStart
     */
    private boolean overlaps(LocalDateTime aStart, LocalDateTime aEnd,
                             LocalDateTime bStart, LocalDateTime bEnd) {

        // If any endpoints are null, treat as non-overlapping.
        // (Test-drive appointments should always have full times.)
        if (aStart == null || aEnd == null || bStart == null || bEnd == null) {
            return false;
        }

        return aStart.isBefore(bEnd) && aEnd.isAfter(bStart);
    }
}
