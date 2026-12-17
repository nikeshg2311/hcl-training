package com.hcl.jfs27.ticket.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "category")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Long id;

    @Column(name = "category_name", length = 100, unique = true, nullable = false)
    private String name;

    public Category(String name) { this.name = name; }
    public String getName() { return name; }

    protected Category() {}
    public Long getId() { return id; }
}
