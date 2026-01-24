package com.victornastase.bootiful_hexagonal.layered.service;

import com.victornastase.bootiful_hexagonal.layered.dto.BookRequest;
import com.victornastase.bootiful_hexagonal.layered.dto.BookResponse;
import com.victornastase.bootiful_hexagonal.layered.model.Book;
import com.victornastase.bootiful_hexagonal.layered.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public BookResponse createBook(BookRequest request) {
        Book book = new Book(
                request.title(),
                request.author(),
                request.isbn(),
                request.publishedYear()
        );
        Book saved = bookRepository.save(book);
        return toResponse(saved);
    }

    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public BookResponse getBookById(Long id) {
        return bookRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new BookNotFoundException(id));
    }

    public BookResponse updateBook(Long id, BookRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));

        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setIsbn(request.isbn());
        book.setPublishedYear(request.publishedYear());

        Book updated = bookRepository.save(book);
        return toResponse(updated);
    }

    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new BookNotFoundException(id);
        }
        bookRepository.deleteById(id);
    }

    private BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getPublishedYear()
        );
    }

    public static class BookNotFoundException extends RuntimeException {
        public BookNotFoundException(Long id) {
            super("Book not found with id: " + id);
        }
    }
}
