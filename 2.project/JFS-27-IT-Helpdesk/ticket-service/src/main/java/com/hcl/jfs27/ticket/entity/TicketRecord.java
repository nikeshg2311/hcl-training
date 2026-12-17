package com.hcl.jfs27.ticket.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ticket")
public class TicketRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ticket_id")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "requester_id")
    private Requester requester;

    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id")
    private Category category;

    private Long groupId;
    private Long policyId;
    private String title;
    @Column(columnDefinition = "TEXT")
    private String description;
    private String priority;
    private String status = "OPEN";
    private LocalDateTime closedAt;

    public TicketRecord(Requester requester, Category category, Long groupId, Long policyId,
                        String title, String description, String priority) {
        this.requester = requester;
        this.category = category;
        this.groupId = groupId;
        this.policyId = policyId;
        this.title = title;
        this.description = description;
        this.priority = priority;
    }

    public void update(String status, String priority, String description) {
        if (!this.status.equals(status)) {
            closedAt = status.equals("CLOSED") ? LocalDateTime.now() : null;
        }
        this.status = status;
        this.priority = priority;
        this.description = description;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getPriority() { return priority; }
    public String getStatus() { return status; }
    public LocalDateTime getClosedAt() { return closedAt; }
    public Category getCategory() { return category; }
    public Requester getRequester() { return requester; }

    protected TicketRecord() {}
    public Long getId() { return id; }
}
