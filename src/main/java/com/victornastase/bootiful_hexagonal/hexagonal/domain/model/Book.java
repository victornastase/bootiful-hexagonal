package com.victornastase.bootiful_hexagonal.hexagonal.domain.model;

/**
 * Pure domain model - no framework dependencies.
 * This class represents the core business entity.
 */
public class Book {

    private Long id;
    private String title;
    private String author;
    private String isbn;
    private Integer publishedYear;

    public Book(Long id, String title, String author, String isbn, Integer publishedYear) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.publishedYear = publishedYear;
    }

    public static Book create(String title, String author, String isbn, Integer publishedYear) {
        return new Book(null, title, author, isbn, publishedYear);
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public Integer getPublishedYear() {
        return publishedYear;
    }

    public Book withId(Long id) {
        return new Book(id, this.title, this.author, this.isbn, this.publishedYear);
    }

    public Book update(String title, String author, String isbn, Integer publishedYear) {
        return new Book(this.id, title, author, isbn, publishedYear);
    }
}
