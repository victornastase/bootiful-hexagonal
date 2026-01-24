package com.victornastase.bootiful_hexagonal.hexagonal.domain;

import com.victornastase.bootiful_hexagonal.hexagonal.domain.model.Book;
import com.victornastase.bootiful_hexagonal.hexagonal.domain.port.in.CreateBookUseCase;
import com.victornastase.bootiful_hexagonal.hexagonal.domain.port.in.DeleteBookUseCase;
import com.victornastase.bootiful_hexagonal.hexagonal.domain.port.in.GetBookUseCase;
import com.victornastase.bootiful_hexagonal.hexagonal.domain.port.in.UpdateBookUseCase;
import com.victornastase.bootiful_hexagonal.hexagonal.domain.port.out.BookRepository;

import java.util.List;
import java.util.Optional;

/**
 * Domain service implementing all use cases.
 * This is where business logic lives.
 * Note: No Spring annotations here - the domain should be framework-agnostic.
 */
public class BookService implements CreateBookUseCase, GetBookUseCase, UpdateBookUseCase, DeleteBookUseCase {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public Book createBook(CreateBookCommand command) {
        Book book = Book.create(
                command.title(),
                command.author(),
                command.isbn(),
                command.publishedYear()
        );
        return bookRepository.save(book);
    }

    @Override
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    @Override
    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }

    @Override
    public Optional<Book> updateBook(Long id, UpdateBookCommand command) {
        return bookRepository.findById(id)
                .map(existing -> existing.update(
                        command.title(),
                        command.author(),
                        command.isbn(),
                        command.publishedYear()
                ))
                .map(bookRepository::save);
    }

    @Override
    public boolean deleteBook(Long id) {
        if (bookRepository.existsById(id)) {
            bookRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
