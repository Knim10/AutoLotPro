package bootstrap;

import model.*;
import repository.ServiceTicketRepository;
import service.ServiceQueueManager;

import java.time.LocalDateTime;

/**
 * Seeds some sample service tickets into the queue and optionally into a repository.
 */
public class SampleServiceDataLoader {

    public static void loadSampleServiceTickets(ServiceQueueManager queue,
                                                ServiceTicketRepository repo) {
        Customer c1 = new Customer("C001", "Alice", "Driver", "555-1111", "alice@example.com");
        Customer c2 = new Customer("C002", "Bob", "Rider", "555-2222", "bob@example.com");
        Customer c3 = new Customer("C003", "Carol", "Commuter", "555-3333", "carol@example.com");

        LocalDateTime now = LocalDateTime.now();

        ServiceTicket t1 = new ServiceTicket(
                "T001", "1HGCM82633A004352", c1,
                now.minusHours(3), now.plusHours(2),
                ServiceSeverity.HIGH, ServiceStatus.OPEN, "Brake inspection"
        );

        ServiceTicket t2 = new ServiceTicket(
                "T002", "3FA6P0H70HR123456", c2,
                now.minusHours(1), now.plusHours(1),
                ServiceSeverity.CRITICAL, ServiceStatus.OPEN, "No start / tow-in"
        );

        ServiceTicket t3 = new ServiceTicket(
                "T003", "5YJ3E1EA7JF000001", c3,
                now.minusHours(2), now.plusHours(5),
                ServiceSeverity.MEDIUM, ServiceStatus.OPEN, "Scheduled maintenance"
        );

        queue.enqueue(t1);
        queue.enqueue(t2);
        queue.enqueue(t3);

        // repo is for history; you may or may not want to pre-fill it
        if (repo != null) {
            // For now, we leave it empty so it records completed tickets only.
        }
    }
}
