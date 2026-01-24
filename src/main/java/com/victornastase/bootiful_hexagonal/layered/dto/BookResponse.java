package com.victornastase.bootiful_hexagonal.layered.dto;

public record BookResponse(
        Long id,
        String title,
        String author,
        String isbn,
        Integer publishedYear
) {
}
