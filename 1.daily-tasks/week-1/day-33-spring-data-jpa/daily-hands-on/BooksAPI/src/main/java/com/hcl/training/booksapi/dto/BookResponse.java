package com.hcl.training.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
@Schema(description = "Book Response", example = """
        {"id":4,"title":"Java Basics","author":"Sam","price":299,"isbn":"9780306406157"}
        """)
public record BookResponse(
        Long id,
        String title,
        String author,
        double price,
        @Schema(nullable = true) String isbn,
        long version,
        @Schema(nullable = true) String borrower
) {
}
