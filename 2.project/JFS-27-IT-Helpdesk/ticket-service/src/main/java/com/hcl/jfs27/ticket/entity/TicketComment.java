package com.hcl.jfs27.ticket.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "`comment`")
public class TicketComment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "comment_id")
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id")
    private TicketRecord ticket;

    @ManyToOne(optional = false)
    @JoinColumn(name = "author_id")
    private Requester author;

    @Column(columnDefinition = "TEXT")
    private String content;
    @Column(name = "is_internal")
    private boolean internal;
    private LocalDateTime createdAt;

    public TicketComment(TicketRecord ticket, Requester author, String content) {
        this.ticket = ticket;
        this.author = author;
        this.content = content;
        this.createdAt = LocalDateTime.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS);
    }

    public Requester getAuthor() { return author; }
    public String getContent() { return content; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    protected TicketComment() {}
    public Long getId() { return id; }
}
