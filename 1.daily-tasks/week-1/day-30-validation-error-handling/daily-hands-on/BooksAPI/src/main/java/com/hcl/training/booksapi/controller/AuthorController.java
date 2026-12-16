package com.hcl.training.booksapi.controller;

import com.hcl.training.booksapi.dto.BookResponse;
import com.hcl.training.booksapi.service.BookService;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/authors")
public class AuthorController {

    private final BookService bookService;

    // Constructor injection
    public AuthorController(BookService bookService) {
        this.bookService = bookService;
    }

    // GET - Retrieve all books belonging to an author
    @GetMapping(
            value = "/{id}/books",
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<List<BookResponse>> getBooksByAuthor(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                bookService.getBooksByAuthor(id));
    }
}