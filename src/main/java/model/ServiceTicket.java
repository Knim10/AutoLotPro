package model;

import java.time.LocalDateTime;
import java.util.Objects;

public class ServiceTicket {
    private final String id;
    private final String vin;
    private final Customer customer;
    private final LocalDateTime createdAt;
    private LocalDateTime promisedBy;
    private ServiceSeverity severity;
    private ServiceStatus status;
    private String description;

    public ServiceTicket(String id, String vin, Customer customer,
                         LocalDateTime createdAt, LocalDateTime promisedBy,
                         ServiceSeverity severity, ServiceStatus status,
                         String description) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Ticket id must not be null or blank");
        }
        if (vin == null || vin.isBlank()) {
            throw new IllegalArgumentException("VIN must not be null or blank");
        }
        this.id = id;
        this.vin = vin;
        this.customer = customer;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
        this.promisedBy = promisedBy;
        this.severity = severity != null ? severity : ServiceSeverity.MEDIUM;
        this.status = status != null ? status : ServiceStatus.OPEN;
        this.description = description;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getPromisedBy() {
        return promisedBy;
    }

    public void setPromisedBy(LocalDateTime promisedBy) {
        this.promisedBy = promisedBy;
    }

    public ServiceSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(ServiceSeverity severity) {
        this.severity = severity;
    }

    public ServiceStatus getStatus() {
        return status;
    }

    public void setStatus(ServiceStatus status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceTicket)) return false;
        ServiceTicket that = (ServiceTicket) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
