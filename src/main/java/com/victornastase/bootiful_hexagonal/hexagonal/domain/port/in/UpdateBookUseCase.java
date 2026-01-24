package com.victornastase.bootiful_hexagonal.hexagonal.domain.port.in;

import com.victornastase.bootiful_hexagonal.hexagonal.domain.model.Book;

import java.util.Optional;

/**
 * Driving port (inbound) - defines the use case for updating a book.
 */
public interface UpdateBookUseCase {

    Optional<Book> updateBook(Long id, UpdateBookCommand command);

    record UpdateBookCommand(
            String title,
            String author,
            String isbn,
            Integer publishedYear
    ) {
    }
}
