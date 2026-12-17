package com.hcl.training.booksapi.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "books")
public class Book {
    protected Book() {}

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;
    private String title;
    @Column(length = 150, nullable = false)
    private String author;
    private double price;
    @Column(length = 25)
    private String isbn;

    public Book(Long id, String title, String author, double price, String isbn) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.price = price;
        this.isbn = isbn;
    }

    public String getIsbn() {
        return isbn;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public double getPrice() {
        return price;
    }
}
