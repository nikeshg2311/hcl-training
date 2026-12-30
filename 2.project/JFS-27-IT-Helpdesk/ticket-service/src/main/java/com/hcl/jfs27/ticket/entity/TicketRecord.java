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

    @Version
    private long version;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "ticket", fetch = FetchType.LAZY)
    private java.util.List<TicketComment> comments = new java.util.ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "ticket_kb_article",
            joinColumns = @JoinColumn(name = "ticket_id"),
            inverseJoinColumns = @JoinColumn(name = "article_id"))
    private java.util.Set<KnowledgeArticle> articles = new java.util.HashSet<>();

    public long getVersion() { return version; }
    public java.util.List<TicketComment> getComments() { return comments; }
    public java.util.Set<KnowledgeArticle> getArticles() { return articles; }

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "requester_id")
    private Requester requester;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    private Long groupId;
    private Long policyId;
    private String title;
    @Column(updatable = false)
    private String ownerUsername;

    public void setOwnerUsername(String ownerUsername) { this.ownerUsername = ownerUsername; }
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
