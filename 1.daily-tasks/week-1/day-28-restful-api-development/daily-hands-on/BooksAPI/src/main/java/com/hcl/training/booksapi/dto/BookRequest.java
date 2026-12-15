package com.hcl.training.booksapi.dto;

public record BookRequest(
        String title,
        String author,
        Double price
) {
}