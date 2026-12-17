package com.hcl.training.booksapi.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record BorrowRequest(
        @NotBlank @Size(max = 100) String borrower,
        @NotEmpty @Size(max = 50) List<@NotNull @Valid Item> books) {
    public record Item(@NotNull @Positive Long id, @NotNull @PositiveOrZero Long version) {}
}
