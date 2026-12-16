package com.hcl.training.booksapi.dto;

public record BookResponse(
        Long id,
        String title,
        String author,
        double price,
        String isbn
) {
}