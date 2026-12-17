package com.hcl.training.booksapi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import com.hcl.training.booksapi.error.ApiProblem;

import com.hcl.training.booksapi.dto.BookResponse;
import com.hcl.training.booksapi.service.BookService;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Authors")
@RestController
@RequestMapping("/api/v1/authors")
public class AuthorController {

    private final BookService bookService;

    // Constructor injection
    public AuthorController(BookService bookService) {
        this.bookService = bookService;
    }

    // GET - Retrieve all books belonging to an author
    @Operation(summary = "List books by author",
            description = "Use the author registry ID. Author 1 initially corresponds to James Gosling.")
    @ApiResponse(responseCode = "200", description = "Books by the selected author",
            useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid path parameter",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class),
                    examples = @ExampleObject(value = """
                            {"status":400,"title":"Bad Request","detail":"Invalid request parameter","errors":[{"field":"id","message":"Invalid value for this parameter"}]}
                            """)))
    @ApiResponse(responseCode = "404", description = "Author not found",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class),
                    examples = @ExampleObject(value = """
                            {"status":404,"title":"Not Found","detail":"Author not found with ID: 999","errors":[]}
                            """)))
    @GetMapping(
            value = "/{id}/books",
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<List<BookResponse>> getBooksByAuthor(
            @Parameter(description = "Author ID", example = "1")
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                bookService.getBooksByAuthor(id));
    }
}
