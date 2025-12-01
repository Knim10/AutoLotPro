package repository;

import model.ServiceStatus;
import model.ServiceTicket;

import java.util.List;
import java.util.Optional;

/**
 * Abstraction over service ticket storage..
 */
public interface ServiceTicketRepository {

    void add(ServiceTicket ticket);

    boolean removeById(String id);

    Optional<ServiceTicket> findById(String id);

    List<ServiceTicket> findAll();

    List<ServiceTicket> findByVin(String vin);

    List<ServiceTicket> findByStatus(ServiceStatus status);

    long count();

    void clear();
}
