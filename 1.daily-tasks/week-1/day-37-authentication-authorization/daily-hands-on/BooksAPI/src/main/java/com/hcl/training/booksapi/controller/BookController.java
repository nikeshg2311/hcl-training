package com.hcl.training.booksapi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import com.hcl.training.booksapi.error.ApiProblem;

import com.hcl.training.booksapi.dto.BookRequest;
import com.hcl.training.booksapi.dto.BookResponse;
import com.hcl.training.booksapi.dto.BookPatchRequest;
import com.hcl.training.booksapi.service.BookService;

import jakarta.validation.Valid;
import com.hcl.training.booksapi.dto.BorrowRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Tag(name = "Books")
@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private final BookService bookService;

    // Constructor injection
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @Operation(summary = "Borrow one or more books atomically",
            description = "Supply each book ID and version from GET. A failed item rolls back the entire request.")
    @ApiResponse(responseCode = "200", description = "Borrowed books", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content)
    @ApiResponse(responseCode = "404", description = "Unknown book", content = @Content)
    @ApiResponse(responseCode = "409", description = "Already borrowed or stale version", content = @Content)
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('USER','ADMIN') and #p0.borrower() == authentication.name")
    @PostMapping("/borrow")
    public List<BookResponse> borrow(@Valid @RequestBody BorrowRequest request) {
        return bookService.borrow(request);
    }

    @Operation(summary = "List books",
            description = "Search by title, author or both using case-insensitive substrings. Omit both to list all books.")
    @ApiResponse(responseCode = "200", description = "Matching books, possibly an empty list",
            useReturnTypeSchema = true)
    @GetMapping(produces = {
            MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE
    })
    public ResponseEntity<List<BookResponse>> getAllBooks(
            @Parameter(description = "Part of the book title", example = "Java")
            @RequestParam(name = "title", required = false)
            String title,
            @Parameter(description = "Partial author name, ignoring case", example = "gosling")
            @RequestParam(name = "author", required = false) String author,
            @RequestParam(name = "page", required = false) Integer page,
            @RequestParam(name = "size", required = false) Integer size,
            @Parameter(description = "id, title, price or author.name followed by asc or desc")
            @RequestParam(name = "sort", defaultValue = "id,asc") String sort) {

        var results = bookService.search(title, author, ListOptions.parse(page, size, sort));
        return ResponseEntity.ok().header("X-Total-Count", Long.toString(results.getTotalElements()))
                .body(results.getContent());
    }

    // GET - Retrieve a specific book
    @Operation(summary = "Find a book",
            description = "Look up a book by its generated ID.")
    @ApiResponse(responseCode = "200", description = "Book details",
            useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid path parameter",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class),
                    examples = @ExampleObject(value = """
                            {"status":400,"title":"Bad Request","detail":"Invalid request parameter","errors":[{"field":"id","message":"Invalid value for this parameter"}]}
                            """)))
    @ApiResponse(responseCode = "404", description = "Book not found",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class),
                    examples = @ExampleObject(value = """
                            {"status":404,"title":"Not Found","detail":"Book not found with ID: 999","errors":[]}
                            """)))
    @GetMapping(
            value = "/{id}",
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<BookResponse> getBookById(
            @Parameter(description = "Book ID", example = "1")
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                bookService.getBookById(id));
    }

    // POST - Create a new book
    @Operation(summary = "Create a book",
            description = "Supply a title, author and positive price. ISBN is optional and its checksum is verified.")
    @ApiResponse(responseCode = "201", description = "Book created. Location contains the new URI.",
            useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid input",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class),
                    examples = @ExampleObject(value = """
                            {"status":400,"title":"Bad Request","detail":"Request validation failed","errors":[{"field":"isbn","message":"must be a valid ISBN-10 or ISBN-13"}]}
                            """)))
    @PostMapping(
            consumes = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            },
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<BookResponse> createBook(
            @Valid @RequestBody BookRequest request) {

        BookResponse response =
                bookService.createBook(request);

        URI location = URI.create(
                "/api/v1/books/" + response.id());

        return ResponseEntity
                .created(location)
                .body(response);
    }

    // PUT - Replace book details
    @Operation(summary = "Replace a book",
            description = "Supply all required fields. Omitting ISBN clears its previous value.")
    @ApiResponse(responseCode = "200", description = "Replacement book",
            useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid input",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class),
                    examples = @ExampleObject(value = """
                            {"status":400,"title":"Bad Request","detail":"Request validation failed","errors":[{"field":"isbn","message":"must be a valid ISBN-10 or ISBN-13"}]}
                            """)))
    @ApiResponse(responseCode = "404", description = "Book not found",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class),
                    examples = @ExampleObject(value = """
                            {"status":404,"title":"Not Found","detail":"Book not found with ID: 999","errors":[]}
                            """)))
    @PutMapping(
            value = "/{id}",
            consumes = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            },
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<BookResponse> updateBook(
            @Parameter(description = "Book ID", example = "1")
            @PathVariable("id") Long id,
            @Valid @RequestBody BookRequest request) {

        return ResponseEntity.ok(
                bookService.updateBook(id, request));
    }

    // PATCH - Partially update book details
    @Operation(summary = "Edit a book",
            description = "Supply at least one field. Omitted or null fields keep their current values.")
    @ApiResponse(responseCode = "200", description = "Updated book",
            useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid input",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class),
                    examples = @ExampleObject(value = """
                            {"status":400,"title":"Bad Request","detail":"Request validation failed","errors":[{"field":"price","message":"must be greater than 0"}]}
                            """)))
    @ApiResponse(responseCode = "404", description = "Book not found",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class),
                    examples = @ExampleObject(value = """
                            {"status":404,"title":"Not Found","detail":"Book not found with ID: 999","errors":[]}
                            """)))
    @PatchMapping(
            value = "/{id}",
            consumes = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            },
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<BookResponse> patchBook(
            @Parameter(description = "Book ID", example = "1")
            @PathVariable("id") Long id,
            @Valid @RequestBody BookPatchRequest request) {

        return ResponseEntity.ok(
                bookService.patchBook(id, request));
    }

    // DELETE - Remove a book
    @Operation(summary = "Delete a book",
            description = "Remove the book identified by the path parameter. Example ID 1 targets a seeded book.")
    @ApiResponse(responseCode = "204", description = "Book deleted. The response has no body.", content = @Content)
    @ApiResponse(responseCode = "400", description = "Invalid path parameter",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class),
                    examples = @ExampleObject(value = """
                            {"status":400,"title":"Bad Request","detail":"Invalid request parameter","errors":[{"field":"id","message":"Invalid value for this parameter"}]}
                            """)))
    @ApiResponse(responseCode = "404", description = "Book not found",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class),
                    examples = @ExampleObject(value = """
                            {"status":404,"title":"Not Found","detail":"Book not found with ID: 999","errors":[]}
                            """)))
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(
            @Parameter(description = "Book ID", example = "1")
            @PathVariable("id") Long id) {

        bookService.deleteBook(id);

        return ResponseEntity.noContent().build();
    }
}
