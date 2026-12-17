package com.hcl.training.booksapi.mapper;

import com.hcl.training.booksapi.entity.Book;
import com.hcl.training.booksapi.entity.Author;
import com.hcl.training.booksapi.dto.BookRequest;
import com.hcl.training.booksapi.dto.BookResponse;

import org.springframework.stereotype.Component;

@Component
public class BookMapper {

    public Book toEntity(Author author, BookRequest request) {

        return new Book(
                request.title(),
                author,
                request.price(),
                request.isbn()
        );
    }

    public BookResponse toResponse(Book book) {

        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor().getName(),
                book.getPrice(),
                book.getIsbn(),
                book.getVersion(),
                book.getBorrower()
        );
    }
}
