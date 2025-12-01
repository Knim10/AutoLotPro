package service;

import model.ServiceSeverity;
import model.ServiceTicket;
import repository.ServiceTicketRepository;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Manages a priority-based triage queue of service tickets.
 *
 * Ordering rules:
 *   1. Highest severity first (CRITICAL → HIGH → MEDIUM → LOW)
 *   2. Earliest promised-by time next (null values go last)
 *   3. Earliest creation time last (FIFO within same priority)
 *
 * Completed tickets are stored in a history list, and optionally persisted
 * using a ServiceTicketRepository.
 */
public class ServiceQueueManager {

    private final PriorityQueue<ServiceTicket> queue;   // live triage queue
    private final LinkedList<ServiceTicket> history;     // processed tickets
    private final ServiceTicketRepository repository;    // optional persistence target

    public ServiceQueueManager() {
        this(null);
    }

    /**
     * Constructs the queue manager.
     * If a repository is provided, completed tickets get stored there.
     */
    public ServiceQueueManager(ServiceTicketRepository repository) {
        this.queue = new PriorityQueue<>(createComparator());
        this.history = new LinkedList<>();
        this.repository = repository;
    }

    /**
     * Creates the comparator that defines queue ordering.
     *
     * Priority breakdown:
     *   - Severity: mapped to numeric weights (CRITICAL=4 … LOW=1)
     *     Higher severity sorts first → reversed() is applied.
     *
     *   - Promised-by: earlier dates have higher priority.
     *     nullsLast ensures tickets with no promised-by time are evaluated last.
     *
     *   - CreatedAt: used as a final tiebreaker.
     *     Earlier creation = higher priority.
     */
    private static Comparator<ServiceTicket> createComparator() {
        return Comparator
                // severity as primary key
                .comparingInt((ServiceTicket t) -> severityRank(t.getSeverity()))
                .reversed()
                // promised-by time as secondary key
                .thenComparing(ServiceTicket::getPromisedBy,
                        Comparator.nullsLast(LocalDateTime::compareTo))
                // creation time as final tiebreaker
                .thenComparing(ServiceTicket::getCreatedAt);
    }

    /**
     * Returns a numeric severity ranking used in the comparator.
     * Higher numbers = higher priority.
     */
    private static int severityRank(ServiceSeverity severity) {
        if (severity == null) {
            return 0;
        }
        switch (severity) {
            case CRITICAL: return 4;
            case HIGH:     return 3;
            case MEDIUM:   return 2;
            case LOW:
            default:       return 1;
        }
    }

    /**
     * Adds a new ticket to the triage queue.
     */
    public synchronized void enqueue(ServiceTicket ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("ticket must not be null");
        }
        queue.add(ticket);
    }

    /**
     * Returns (but does not remove) the next ticket in line.
     */
    public synchronized ServiceTicket peekNext() {
        return queue.peek();
    }

    /**
     * Removes and returns the next ticket in priority order.
     * Also:
     *   - Appends the ticket to the in-memory history list.
     *   - If a repository is provided, saves it for persistence/reporting.
     */
    public synchronized ServiceTicket dequeueNext() {
        ServiceTicket next = queue.poll();
        if (next != null) {
            history.add(next);
            if (repository != null) {
                repository.add(next);
            }
        }
        return next;
    }

    /** Returns true if no tickets are waiting. */
    public synchronized boolean isEmpty() {
        return queue.isEmpty();
    }

    /** Returns the number of tickets in the queue. */
    public synchronized int size() {
        return queue.size();
    }

    /**
     * Returns a snapshot of the queue *sorted by the same comparator*.
     * PriorityQueue does not guarantee iterator ordering, so we:
     *   1. Copy into a list
     *   2. Sort using the same comparator as the queue
     *   3. Return it as a view for UI display
     *
     * This ensures the Service Queue tab always displays
     * a correctly ordered view.
     */
    public synchronized List<ServiceTicket> snapshotQueue() {
        return new ArrayList<>(queue)
                .stream()
                .sorted(createComparator())
                .toList();
    }

    /**
     * Returns a list of completed service tickets.
     * This includes everything processed through dequeueNext().
     */
    public synchronized List<ServiceTicket> getHistory() {
        return new ArrayList<>(history);
    }

    /**
     * Clears the live queue and historical records.
     * If a repository exists, it is cleared as well.
     */
    public synchronized void clear() {
        queue.clear();
        history.clear();
        if (repository != null) {
            repository.clear();
        }
    }
}
