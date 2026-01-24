package com.victornastase.bootiful_hexagonal.layered.dto;

public record BookRequest(
        String title,
        String author,
        String isbn,
        Integer publishedYear
) {
}
