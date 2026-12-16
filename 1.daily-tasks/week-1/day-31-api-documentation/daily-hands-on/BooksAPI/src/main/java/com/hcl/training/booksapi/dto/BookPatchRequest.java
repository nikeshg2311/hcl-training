package com.hcl.training.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.hcl.training.booksapi.validation.ValidIsbn;
import jakarta.validation.constraints.*;

@Schema(description = "Book Patch Request", example = """
        {"price":249}
        """)
public record BookPatchRequest(
        @Pattern(regexp = "(?sU).*\\S.*", message = "must not be blank") @Size(max = 255) String title,
        @Pattern(regexp = "(?sU).*\\S.*", message = "must not be blank") @Size(max = 150) String author,
        @Positive Double price,
        @Size(max = 25) @ValidIsbn String isbn
) {
}
