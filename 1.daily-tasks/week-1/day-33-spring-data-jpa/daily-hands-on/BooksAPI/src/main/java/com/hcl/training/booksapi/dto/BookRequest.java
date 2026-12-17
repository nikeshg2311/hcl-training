package com.hcl.training.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.hcl.training.booksapi.validation.ValidIsbn;
import jakarta.validation.constraints.*;

@Schema(description = "Book Request", example = """
        {"title":"Java Basics","author":"Sam","price":299,"isbn":"9780306406157"}
        """)
public record BookRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 150) String author,
        @NotNull @Positive Double price,
        @Size(max = 25) @ValidIsbn String isbn
) {
    public BookRequest(String title, String author, Double price) {
        this(title, author, price, null);
    }
}
