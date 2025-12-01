package service;

import model.*;
import repository.AppointmentRepository;
import repository.InMemoryAppointmentRepository;
import repository.InMemoryInventoryRepository;
import repository.InventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for AppointmentSchedulerService conflict detection.
 */
public class AppointmentSchedulerServiceTest {

    private AppointmentRepository appointmentRepo;
    private InventoryRepository inventoryRepo;
    private AppointmentSchedulerService scheduler;
    private Customer customer;

    @BeforeEach
    void setUp() {
        appointmentRepo = new InMemoryAppointmentRepository();
        inventoryRepo = new InMemoryInventoryRepository();

        // Add one car to inventory so VIN lookups succeed
        Car car = new Car("VIN123", "Toyota", "Camry", 2020,
                20000.0, 30000, LocalDate.now(), CarStatus.AVAILABLE);
        inventoryRepo.add(car);

        scheduler = new AppointmentSchedulerService(appointmentRepo, inventoryRepo);
        customer = new Customer("CUST1", "Test", "Driver", "555-0000", "driver@example.com");
    }

    @Test
    void scheduleTestDrive_noExistingConflict_shouldSucceed() {
        LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0);

        Appointment appt = scheduler.scheduleTestDrive(
                customer,
                "VIN123",
                start,
                60
        );

        assertNotNull(appt.getId());
        assertEquals("VIN123", appt.getVin());
        assertEquals(AppointmentType.TEST_DRIVE, appt.getType());
        assertEquals(1, appointmentRepo.findAll().size());
    }

    @Test
    void scheduleTestDrive_overlappingTimes_shouldThrow() {
        LocalDateTime day = LocalDateTime.now().plusDays(1);

        // First appointment: 10:00 - 11:00
        scheduler.scheduleTestDrive(
                customer,
                "VIN123",
                day.withHour(10).withMinute(0),
                60
        );

        // Second appointment: 10:30 - 11:30 -> overlaps
        assertThrows(IllegalStateException.class, () ->
                scheduler.scheduleTestDrive(
                        customer,
                        "VIN123",
                        day.withHour(10).withMinute(30),
                        60
                ));
    }

    @Test
    void scheduleTestDrive_backToBack_shouldBeAllowed() {
        LocalDateTime day = LocalDateTime.now().plusDays(1);

        // 10:00 - 11:00
        scheduler.scheduleTestDrive(
                customer,
                "VIN123",
                day.withHour(10).withMinute(0),
                60
        );

        // 11:00 - 12:00 (starts exactly when the previous ends)
        assertDoesNotThrow(() ->
                scheduler.scheduleTestDrive(
                        customer,
                        "VIN123",
                        day.withHour(11).withMinute(0),
                        60
                ));
    }

    @Test
    void scheduleTestDrive_unknownVin_shouldThrow() {
        LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(9).withMinute(0);

        assertThrows(IllegalArgumentException.class, () ->
                scheduler.scheduleTestDrive(
                        customer,
                        "UNKNOWNVIN",
                        start,
                        60
                ));
    }
}
