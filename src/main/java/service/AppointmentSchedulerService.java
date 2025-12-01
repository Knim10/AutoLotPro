package service;

import model.Appointment;
import model.AppointmentType;
import model.Car;
import model.Customer;
import repository.AppointmentRepository;
import repository.InventoryRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service responsible for scheduling test-drive appointments.
 * Ensures that:
 *   - VIN exists in inventory
 *   - Input fields are valid
 *   - No scheduling conflicts occur for the same vehicle
 */
public class AppointmentSchedulerService {

    private final AppointmentRepository appointmentRepository;
    private final InventoryRepository inventoryRepository;

    /**
     * Creates a new scheduler using the given repositories.
     *
     * @param appointmentRepository stores scheduled appointments
     * @param inventoryRepository   used to verify VINs exist
     */
    public AppointmentSchedulerService(AppointmentRepository appointmentRepository,
                                       InventoryRepository inventoryRepository) {
        if (appointmentRepository == null || inventoryRepository == null) {
            throw new IllegalArgumentException("repositories must not be null");
        }
        this.appointmentRepository = appointmentRepository;
        this.inventoryRepository = inventoryRepository;
    }

    /**
     * Creates a new test-drive appointment for a given customer + VIN.
     *
     * Validation steps:
     *   1. Ensure all required fields exist (customer, VIN, startTime).
     *   2. Ensure VIN exists in inventory.
     *   3. Calculate end time using duration.
     *   4. Check all existing appointments for the same VIN to ensure
     *      there is *no overlap* in time windows.
     *
     * Overlap logic explanation:
     *   Two time intervals (A and B) overlap if:
     *       A.start < B.end  AND  A.end > B.start
     *
     * This ensures:
     *   - Back-to-back appointments are allowed.
     *   - Any partial overlap is rejected.
     *
     * @throws IllegalArgumentException for invalid inputs or unknown VIN
     * @throws IllegalStateException    if time window overlaps an existing appointment
     */
    public Appointment scheduleTestDrive(Customer customer,
                                         String vin,
                                         LocalDateTime startTime,
                                         int durationMinutes) {

        // Basic input validation
        if (customer == null) {
            throw new IllegalArgumentException("customer must not be null");
        }
        if (vin == null || vin.isBlank()) {
            throw new IllegalArgumentException("VIN must not be null or blank");
        }
        if (startTime == null) {
            throw new IllegalArgumentException("startTime must not be null");
        }
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("durationMinutes must be positive");
        }

        // Ensure the VIN actually exists in inventory
        Optional<Car> carOpt = inventoryRepository.findByVin(vin);
        if (carOpt.isEmpty()) {
            throw new IllegalArgumentException("No car with VIN " + vin + " in inventory");
        }

        // Calculate end time for the appointment
        LocalDateTime endTime = startTime.plusMinutes(durationMinutes);

        // ----- CONFLICT DETECTION LOGIC -----
        // Fetch all appointments already scheduled for this VIN
        List<Appointment> existingForVin = appointmentRepository.findByVin(vin);

        for (Appointment existing : existingForVin) {
            // Skip malformed appointments just in case
            if (existing.getStartTime() == null || existing.getEndTime() == null) {
                continue;
            }

            // Check if the new appointment overlaps the existing one
            boolean overlap =
                    startTime.isBefore(existing.getEndTime()) &&   // starts before existing ends
                    endTime.isAfter(existing.getStartTime());      // ends after existing starts

            if (overlap) {
                // Reject overlapping booking
                throw new IllegalStateException(
                        "Time conflict with existing appointment " + existing.getId());
            }
        }
        // ------------------------------------

        // Generate an appointment ID
        String id = "TD-" + UUID.randomUUID();

        // Create the appointment object
        Appointment appointment = new Appointment(
                id,
                vin,
                customer,
                AppointmentType.TEST_DRIVE,
                startTime,
                endTime
        );

        // Save to repository
        appointmentRepository.add(appointment);

        // Return the newly scheduled appointment
        return appointment;
    }

    /**
     * Returns all scheduled appointments across all VINs.
     */
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }
}
