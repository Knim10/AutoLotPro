package service;

import model.Customer;
import model.ServiceSeverity;
import model.ServiceStatus;
import model.ServiceTicket;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for service triage queue ordering.
 */
public class ServiceQueueManagerTest {

    private ServiceQueueManager queue;
    private Customer dummyCustomer;

    @BeforeEach
    void setUp() {
        queue = new ServiceQueueManager();
        dummyCustomer = new Customer("CUST1", "Test", "Customer", "555-0000", "test@example.com");
    }

    private ServiceTicket ticket(String id,
                                 ServiceSeverity severity,
                                 LocalDateTime createdAt,
                                 LocalDateTime promisedBy) {
        return new ServiceTicket(
                id,
                "VIN-" + id,
                dummyCustomer,
                createdAt,
                promisedBy,
                severity,
                ServiceStatus.OPEN,
                "Test ticket " + id
        );
    }

    @Test
    void enqueue_shouldOrderBySeverityThenPromisedBy() {
        LocalDateTime now = LocalDateTime.now();

        ServiceTicket medium = ticket("MED", ServiceSeverity.MEDIUM,
                now.minusMinutes(30), now.plusHours(4));

        ServiceTicket critical = ticket("CRIT", ServiceSeverity.CRITICAL,
                now.minusMinutes(10), now.plusHours(10));

        ServiceTicket high = ticket("HIGH", ServiceSeverity.HIGH,
                now.minusMinutes(20), now.plusHours(2));

        queue.enqueue(medium);
        queue.enqueue(critical);
        queue.enqueue(high);

        // Expected order by severity: CRITICAL, HIGH, MEDIUM
        ServiceTicket first = queue.dequeueNext();
        ServiceTicket second = queue.dequeueNext();
        ServiceTicket third = queue.dequeueNext();

        assertEquals("CRIT", first.getId());
        assertEquals("HIGH", second.getId());
        assertEquals("MED", third.getId());
    }

    @Test
    void sameSeverityEarlierPromisedByShouldComeFirst() {
        LocalDateTime now = LocalDateTime.now();

        ServiceTicket t1 = ticket("T1", ServiceSeverity.HIGH,
                now.minusMinutes(20), now.plusHours(1));  // earlier promise
        ServiceTicket t2 = ticket("T2", ServiceSeverity.HIGH,
                now.minusMinutes(10), now.plusHours(3));  // later promise

        queue.enqueue(t2);
        queue.enqueue(t1);

        ServiceTicket first = queue.dequeueNext();
        ServiceTicket second = queue.dequeueNext();

        assertEquals("T1", first.getId());
        assertEquals("T2", second.getId());
    }

    @Test
    void sameSeverityAndPromisedBy_shouldBeFifoByCreatedAt() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime promised = now.plusHours(2);

        ServiceTicket older = ticket("OLD", ServiceSeverity.MEDIUM,
                now.minusMinutes(30), promised);
        ServiceTicket newer = ticket("NEW", ServiceSeverity.MEDIUM,
                now.minusMinutes(10), promised);

        queue.enqueue(newer);
        queue.enqueue(older);

        ServiceTicket first = queue.dequeueNext();
        ServiceTicket second = queue.dequeueNext();

        // Even though NEW was enqueued first, OLDER has earlier createdAt
        // and should be served first for FIFO tie-breaking.
        assertEquals("OLD", first.getId());
        assertEquals("NEW", second.getId());
    }

    @Test
    void dequeuedTicketsShouldAppearInHistory() {
        LocalDateTime now = LocalDateTime.now();

        ServiceTicket t1 = ticket("T1", ServiceSeverity.LOW,
                now.minusMinutes(30), now.plusHours(4));
        ServiceTicket t2 = ticket("T2", ServiceSeverity.LOW,
                now.minusMinutes(20), now.plusHours(5));

        queue.enqueue(t1);
        queue.enqueue(t2);

        assertEquals(0, queue.getHistory().size());

        ServiceTicket first = queue.dequeueNext();
        ServiceTicket second = queue.dequeueNext();

        assertNotNull(first);
        assertNotNull(second);

        var history = queue.getHistory();
        assertEquals(2, history.size());
        assertEquals(first.getId(), history.get(0).getId());
        assertEquals(second.getId(), history.get(1).getId());
    }
}
