package com.hcl.training.booksapi.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "authors")
public class Author {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String name;

    protected Author() {}
    public Author(String name) { this.name = name; }
    public String getName() { return name; }
}
