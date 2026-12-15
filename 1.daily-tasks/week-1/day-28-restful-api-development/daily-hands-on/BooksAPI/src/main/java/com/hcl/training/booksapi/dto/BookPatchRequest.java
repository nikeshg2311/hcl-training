package com.hcl.training.booksapi.dto;

public record BookPatchRequest(
        String title,
        String author,
        Double price
) {
}