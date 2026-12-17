package com.hcl.training.booksapi.service;

import com.hcl.training.booksapi.entity.Book;
import com.hcl.training.booksapi.dto.BookRequest;
import com.hcl.training.booksapi.dto.BookResponse;
import com.hcl.training.booksapi.dto.BookPatchRequest;
import com.hcl.training.booksapi.mapper.BookMapper;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.hcl.training.booksapi.entity.Author;
import com.hcl.training.booksapi.repository.AuthorRepository;
import com.hcl.training.booksapi.repository.BookRepository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class BookService {
    private final BookRepository books;
    private final AuthorRepository authors;
    private final BookMapper mapper;

    public BookService(BookRepository books, AuthorRepository authors, BookMapper mapper) {
        this.books = books;
        this.authors = authors;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<BookResponse> getAllBooks(String title, String author) {
        List<Book> results;
        if (title != null && author != null) {
            results = books.findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCase(title, author);
        } else if (author != null) {
            results = books.findByAuthorContainingIgnoreCase(author);
        } else if (title != null) {
            results = books.findByTitleContainingIgnoreCase(title);
        } else {
            results = books.findAll();
        }
        return results.stream().map(mapper::toResponse).toList();
    }

    // Retrieve a specific book
    public BookResponse getBookById(Long id) {

        Book book = findBook(id);

        return mapper.toResponse(book);
    }

    // Create a new book
    public BookResponse createBook(BookRequest request) {

        validateRequest(request);

        request = withRegisteredAuthor(request);

        return mapper.toResponse(books.save(mapper.toEntity(null, request)));
    }

    // Replace all editable book details
    public BookResponse updateBook(
            Long id, BookRequest request) {

        findBook(id);

        validateRequest(request);

        request = withRegisteredAuthor(request);

        Book updatedBook = mapper.toEntity(id, request);

        books.save(updatedBook);

        return mapper.toResponse(updatedBook);
    }

    // Partially update book details
    public BookResponse patchBook(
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

        updatedRequest = withRegisteredAuthor(updatedRequest);

        Book updatedBook = mapper.toEntity(id, updatedRequest);

        books.save(updatedBook);

        return mapper.toResponse(updatedBook);
    }

    // Delete a book
    public void deleteBook(Long id) {

        findBook(id);

        books.deleteById(id);
    }

    // Register an author if not already available
    private BookRequest withRegisteredAuthor(BookRequest request) {
        Author author = authors.findByNameIgnoreCase(request.author())
                .orElseGet(() -> authors.save(new Author(request.author())));
        return new BookRequest(request.title(), author.getName(), request.price(), request.isbn());
    }

    @Transactional(readOnly = true)
    public List<BookResponse> getBooksByAuthor(Long authorId) {
        Author author = authors.findById(authorId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Author not found with ID: " + authorId));
        return books.booksByExactAuthor(author.getName()).stream().map(mapper::toResponse).toList();
    }

    private Book findBook(Long id) {
        return books.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found with ID: " + id));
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
