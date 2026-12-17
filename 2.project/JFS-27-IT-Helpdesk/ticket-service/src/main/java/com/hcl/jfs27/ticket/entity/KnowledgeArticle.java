package com.hcl.jfs27.ticket.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

// The ticket module reads KB articles without taking ownership of their content.
@Entity
@Immutable
@Table(name = "kb_article")
public class KnowledgeArticle {
    @Id
    @Column(name = "article_id")
    private Long id;
    private String title;

    protected KnowledgeArticle() {}
    public Long getId() { return id; }
    public String getTitle() { return title; }
}
