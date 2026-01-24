package com.victornastase.bootiful_hexagonal.hexagonal.adapter.in.web;

public record BookRequest(
        String title,
        String author,
        String isbn,
        Integer publishedYear
) {
}
