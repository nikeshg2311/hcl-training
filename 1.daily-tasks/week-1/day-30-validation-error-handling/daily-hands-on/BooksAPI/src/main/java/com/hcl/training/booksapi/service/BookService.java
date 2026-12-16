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
    private final Map<Long, String> authors = new LinkedHashMap<>();

    private long nextId = 1;
    private long nextAuthorId = 1;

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

        registerAuthor(request.author());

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

        registerAuthor(request.author());

        Book updatedBook = mapper.toEntity(id, request);

        books.put(id, updatedBook);

        return mapper.toResponse(updatedBook);
    }

    // Partially update book details
    public synchronized BookResponse patchBook(
            Long id, BookPatchRequest request) {

        Book existingBook = findBook(id);
        if (request.title() == null && request.author() == null
                && request.price() == null && request.isbn() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "At least one update field is required");
        }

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
                new BookRequest(title, author, price,
                        request.isbn() == null ? existingBook.getIsbn() : request.isbn());

        validateRequest(updatedRequest);

        registerAuthor(updatedRequest.author());

        Book updatedBook = mapper.toEntity(id, updatedRequest);

        books.put(id, updatedBook);

        return mapper.toResponse(updatedBook);
    }

    // Delete a book
    public synchronized void deleteBook(Long id) {

        findBook(id);

        books.remove(id);
    }

    // Register an author if not already available
    private void registerAuthor(String authorName) {

        boolean exists = authors.values()
                .stream()
                .anyMatch(name -> name.equalsIgnoreCase(authorName));

        if (!exists) {
            authors.put(nextAuthorId++, authorName);
        }
    }

    // Retrieve all books belonging to an author
    public synchronized List<BookResponse> getBooksByAuthor(Long authorId) {

        String authorName = authors.get(authorId);

        if (authorName == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Author not found with ID: " + authorId);
        }

        return books.values()
                .stream()
                .filter(book -> book.getAuthor()
                        .equalsIgnoreCase(authorName))
                .map(mapper::toResponse)
                .toList();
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