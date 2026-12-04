
package model;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Objects;

public class Ticket extends BaseEntity {

    private Long ticketId;
    private String title;
    private String description;
    private String category;
    private String priority;
    private TicketStatus status;
    private String createdBy;
    private String assignedTo;
    private String notes;

    // FR7: Records when the ticket was closed.
    private LocalDateTime closedAt;

    public Ticket() {
        super();
    }

    public Ticket(Long ticketId, String title, String description,
                  String category, String priority, String status,
                  String createdBy, String assignedTo) {

        super();

        this.ticketId = ticketId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.status = TicketStatus.fromString(status);
        this.createdBy = createdBy;
        this.assignedTo = assignedTo;
    }

    public Long getTicketId() {
        return Objects.requireNonNull(ticketId, "Ticket ID is required.");
    }


    public void setTicketId(Long ticketId) {
        this.ticketId = ticketId;
        updateTimestamp();
    }

    public String getTitle() {
        return Objects.requireNonNull(title, "Title is required.");
    }


    public void setTitle(String title) {
        this.title = title;
        updateTimestamp();
    }

    public String getDescription() {
        return Optional.ofNullable(description).orElse("");
    }

    public void setDescription(String description) {
        this.description = description;
        updateTimestamp();
    }

    public String getCategory() {
        return Objects.requireNonNull(category, "Category is required.");
    }

    public void setCategory(String category) {
        this.category = category;
        updateTimestamp();
    }

    public String getPriority() {
        return Objects.requireNonNull(priority, "Priority is required.");
    }

    public void setPriority(String priority) {
        this.priority = priority;
        updateTimestamp();
    }

    public String getStatus() {
    return Objects.requireNonNull(
            status, "Status is required.").name();
}

public TicketStatus getStatusType() {
    return Objects.requireNonNull(
            status, "Status is required.");
}


    public void setStatus(String status) {
    this.status = TicketStatus.fromString(status);
    updateTimestamp();
}

public void setStatusType(TicketStatus status) {
    this.status = Objects.requireNonNull(
            status, "Status is required.");
    updateTimestamp();
}

    public String getCreatedBy() {
        return Objects.requireNonNull(createdBy, "Creator is required.");
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        updateTimestamp();
    }

    public String getAssignedTo() {
        return Optional.ofNullable(assignedTo).orElse("");
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
        updateTimestamp();
    }

    public String getNotes() {
        return Optional.ofNullable(notes).orElse("");
    }

    public void setNotes(String notes) {
        this.notes = notes;
        updateTimestamp();
    }

    // FR7: Closure timestamp getter.
    public Optional<LocalDateTime> getClosedAt() {
        return Optional.ofNullable(closedAt);
    }

    // FR7: Closure timestamp setter.
    public void setClosedAt(LocalDateTime closedAt) {
        this.closedAt = closedAt;
        updateTimestamp();
    }

    public void clearClosedAt() {
        this.closedAt = null;
        updateTimestamp();
    }

    @Override
    public String toString() {
        return "Ticket{" +
                "ticketId=" + ticketId +
                ", title='" + title + '\'' +
                ", category='" + category + '\'' +
                ", priority='" + priority + '\'' +
                ", status='" + status + '\'' +
                ", closedAt=" + closedAt +
                '}';
    }
}
