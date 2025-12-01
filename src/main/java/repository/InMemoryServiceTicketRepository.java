package repository;

import model.ServiceStatus;
import model.ServiceTicket;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Thread-safe, in-memory repository for ServiceTicket objects.
 *
 * Characteristics:
 *   • Uses a LinkedList to preserve the order in which tickets were added.
 *     (This matches the idea of a chronological service workflow history.)
 *   • All methods are synchronized for simple thread safety.
 *   • Provides basic lookup, filtering, and removal operations.
 */
public class InMemoryServiceTicketRepository implements ServiceTicketRepository {

    // Keeps tickets in chronological order of insertion.
    private final LinkedList<ServiceTicket> tickets = new LinkedList<>();

    /**
     * Adds a ticket to the end of the list (preserving workflow order).
     */
    @Override
    public synchronized void add(ServiceTicket ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("ticket must not be null");
        }
        tickets.addLast(ticket);
    }

    /**
     * Removes tickets that match the given ID.
     *
     * @return true if at least one ticket was removed.
     */
    @Override
    public synchronized boolean removeById(String id) {
        if (id == null) return false;
        return tickets.removeIf(t -> id.equals(t.getId()));
    }

    /**
     * Finds a ticket by its unique ID.
     */
    @Override
    public synchronized Optional<ServiceTicket> findById(String id) {
        if (id == null) return Optional.empty();
        return tickets.stream()
                .filter(t -> id.equals(t.getId()))
                .findFirst();
    }

    /**
     * Returns a copy of the stored tickets in the order they were added.
     */
    @Override
    public synchronized List<ServiceTicket> findAll() {
        return new LinkedList<>(tickets);
    }

    /**
     * Returns all tickets associated with the given VIN.
     * Useful for service history lookups.
     */
    @Override
    public synchronized List<ServiceTicket> findByVin(String vin) {
        if (vin == null) return List.of();
        return tickets.stream()
                .filter(t -> vin.equals(t.getVin()))
                .collect(Collectors.toList());
    }

    /**
     * Returns all tickets with the specified status
     * (e.g., OPEN, IN_PROGRESS, COMPLETED).
     */
    @Override
    public synchronized List<ServiceTicket> findByStatus(ServiceStatus status) {
        if (status == null) return List.of();
        return tickets.stream()
                .filter(t -> status == t.getStatus())
                .collect(Collectors.toList());
    }

    /**
     * Returns the total number of tickets stored.
     */
    @Override
    public synchronized long count() {
        return tickets.size();
    }

    /**
     * Removes all tickets from the repository.
     */
    @Override
    public synchronized void clear() {
        tickets.clear();
    }
}
