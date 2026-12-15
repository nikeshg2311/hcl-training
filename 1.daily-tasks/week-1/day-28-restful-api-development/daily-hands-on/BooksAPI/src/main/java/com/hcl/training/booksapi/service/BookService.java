package com.hcl.training.booksapi.service;

import com.hcl.training.booksapi.entity.Book;
import com.hcl.training.booksapi.dto.BookRequest;
import com.hcl.training.booksapi.dto.BookResponse;
import com.hcl.training.booksapi.dto.BookPatchRequest;
import com.hcl.training.booksapi.mapper.BookMapper;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;

@Service
public class BookService {

    private final Map<Long, Book> books = new LinkedHashMap<>();

    private long nextId = 1;

    private final BookMapper mapper;

    // Constructor injection and sample data
    public BookService(BookMapper mapper) {

        this.mapper = mapper;

        createBook(new BookRequest(
                "Java Programming", "James Gosling", 499.0));

        createBook(new BookRequest(
                "Python Basics", "Guido van Rossum", 399.0));

        createBook(new BookRequest(
                "Spring Boot Essentials", "John Smith", 599.0));
    }

    // Retrieve all books or search by title
    public synchronized List<BookResponse> getAllBooks(String title) {

        return books.values()
                .stream()
                .filter(book -> title == null ||
                        book.getTitle().toLowerCase(Locale.ROOT)
                                .contains(title.toLowerCase(Locale.ROOT)))
                .map(mapper::toResponse)
                .toList();
    }

    // Retrieve a specific book
    public synchronized BookResponse getBookById(Long id) {

        Book book = findBook(id);

        return mapper.toResponse(book);
    }

    // Create a new book
    public synchronized BookResponse createBook(BookRequest request) {

        validateRequest(request);

        Long id = nextId++;

        Book book = mapper.toEntity(id, request);

        books.put(id, book);

        return mapper.toResponse(book);
    }

    // Replace all editable book details
    public synchronized BookResponse updateBook(
            Long id, BookRequest request) {

        findBook(id);

        validateRequest(request);

        Book updatedBook = mapper.toEntity(id, request);

        books.put(id, updatedBook);

        return mapper.toResponse(updatedBook);
    }

    // Partially update book details
    public synchronized BookResponse patchBook(
            Long id, BookPatchRequest request) {

        Book existingBook = findBook(id);

        String title = request.title() != null
                ? request.title()
                : existingBook.getTitle();

        String author = request.author() != null
                ? request.author()
                : existingBook.getAuthor();

        Double price = request.price() != null
                ? request.price()
                : existingBook.getPrice();

        BookRequest updatedRequest =
                new BookRequest(title, author, price);

        validateRequest(updatedRequest);

        Book updatedBook = mapper.toEntity(id, updatedRequest);

        books.put(id, updatedBook);

        return mapper.toResponse(updatedBook);
    }

    // Delete a book
    public synchronized void deleteBook(Long id) {

        findBook(id);

        books.remove(id);
    }

    // Find a book or return 404
    private Book findBook(Long id) {

        Book book = books.get(id);

        if (book == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Book not found with ID: " + id);
        }

        return book;
    }

    // Validate incoming book details
    private void validateRequest(BookRequest request) {

        if (request.title() == null ||
                request.title().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Book title is required");
        }

        if (request.author() == null ||
                request.author().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Book author is required");
        }

        if (request.price() == null ||
                !Double.isFinite(request.price()) ||
                request.price() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Book price must be a positive finite number");
        }
    }
}