package com.victornastase.bootiful_hexagonal.hexagonal.domain.port.in;

import com.victornastase.bootiful_hexagonal.hexagonal.domain.model.Book;

import java.util.List;
import java.util.Optional;

/**
 * Driving port (inbound) - defines the use case for retrieving books.
 */
public interface GetBookUseCase {

    List<Book> getAllBooks();

    Optional<Book> getBookById(Long id);
}
