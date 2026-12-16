package com.hcl.training.booksapi.mapper;

import com.hcl.training.booksapi.entity.Book;
import com.hcl.training.booksapi.dto.BookRequest;
import com.hcl.training.booksapi.dto.BookResponse;

import org.springframework.stereotype.Component;

@Component
public class BookMapper {

    public Book toEntity(Long id, BookRequest request) {

        return new Book(
                id,
                request.title(),
                request.author(),
                request.price(),
                request.isbn()
        );
    }

    public BookResponse toResponse(Book book) {

        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getPrice(),
                book.getIsbn()
        );
    }
}