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
import java.util.ArrayList;
import com.hcl.training.booksapi.dto.BorrowRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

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
        return search(title, author, Pageable.unpaged()).getContent();
    }

    @Transactional(readOnly = true)
    public Page<BookResponse> search(String title, String author, Pageable pageable) {
        if (pageable.isPaged() && pageable.getOffset() > Integer.MAX_VALUE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page offset is too large");
        }
        return books.search(title, author, pageable).map(mapper::toResponse);
    }

    // All items share the same transaction. A flush sends SQL without committing.
    @Transactional
    public List<BookResponse> borrow(BorrowRequest request) {
        List<BookResponse> result = new ArrayList<>();
        for (BorrowRequest.Item item : request.books()) {
            Book book = findBook(item.id());
            if (book.getVersion() != item.version()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Stale book version. Reload and retry.");
            }
            if (book.getBorrower() != null) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Book already borrowed");
            }
            book.borrow(request.borrower().strip());
            books.flush();
            result.add(mapper.toResponse(book));
        }
        return result;
    }

    // Retrieve a specific book
    public BookResponse getBookById(Long id) {

        Book book = findBook(id);

        return mapper.toResponse(book);
    }

    // Create a new book
    public BookResponse createBook(BookRequest request) {

        validateRequest(request);

        return mapper.toResponse(books.save(mapper.toEntity(resolveAuthor(request), request)));
    }

    // Replace all editable book details
    public BookResponse updateBook(
            Long id, BookRequest request) {

        Book book = findBook(id);
        validateRequest(request);
        book.edit(request.title(), resolveAuthor(request), request.price(), request.isbn());
        books.flush();
        return mapper.toResponse(book);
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
                : existingBook.getAuthor().getName();

        Double price = request.price() != null
                ? request.price()
                : existingBook.getPrice();

        BookRequest updatedRequest =
                new BookRequest(title, author, price,
                        request.isbn() == null ? existingBook.getIsbn() : request.isbn());

        return updateBook(id, updatedRequest);
    }

    // Delete a book
    public void deleteBook(Long id) {

        findBook(id);

        books.deleteById(id);
    }

    // Register an author if not already available
    private Author resolveAuthor(BookRequest request) {
        return authors.findByNameIgnoreCase(request.author())
                .orElseGet(() -> authors.save(new Author(request.author())));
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
