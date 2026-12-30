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
    // Day 32 uses the unique author name as its foreign key.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author", referencedColumnName = "name")
    private Author author;

    @Version
    private long version;
    @Column(length = 100)
    private String borrower;

    public long getVersion() { return version; }
    public String getBorrower() { return borrower; }
    public void borrow(String borrower) { this.borrower = borrower; }

    private double price;
    @Column(length = 25)
    private String isbn;

    public Book(String title, Author author, double price, String isbn) {
        edit(title, author, price, isbn);
    }

    public void edit(String title, Author author, double price, String isbn) {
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

    public Author getAuthor() {
        return author;
    }

    public double getPrice() {
        return price;
    }
}
