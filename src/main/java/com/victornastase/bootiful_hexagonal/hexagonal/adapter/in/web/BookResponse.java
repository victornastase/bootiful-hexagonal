package com.victornastase.bootiful_hexagonal.hexagonal.adapter.in.web;

public record BookResponse(
        Long id,
        String title,
        String author,
        String isbn,
        Integer publishedYear
) {
}
