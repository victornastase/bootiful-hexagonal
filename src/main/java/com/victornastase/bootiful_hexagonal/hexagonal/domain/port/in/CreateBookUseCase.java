package com.victornastase.bootiful_hexagonal.hexagonal.domain.port.in;

import com.victornastase.bootiful_hexagonal.hexagonal.domain.model.Book;

/**
 * Driving port (inbound) - defines the use case for creating a book.
 * This interface is implemented by the domain service and called by adapters.
 */
public interface CreateBookUseCase {

    Book createBook(CreateBookCommand command);

    record CreateBookCommand(
            String title,
            String author,
            String isbn,
            Integer publishedYear
    ) {
    }
}
