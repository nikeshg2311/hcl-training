package com.hcl.training.booksapi.dto;

import com.hcl.training.booksapi.validation.ValidIsbn;
import jakarta.validation.constraints.*;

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
