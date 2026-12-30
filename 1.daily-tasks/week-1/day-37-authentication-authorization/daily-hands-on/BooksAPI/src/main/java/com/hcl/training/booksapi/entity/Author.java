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

    @OneToMany(mappedBy = "author", fetch = FetchType.LAZY)
    private java.util.List<Book> books = new java.util.ArrayList<>();

    public java.util.List<Book> getBooks() { return books; }

    protected Author() {}
    public Author(String name) { this.name = name; }
    public String getName() { return name; }
}
