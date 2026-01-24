package com.victornastase.bootiful_hexagonal.hexagonal.domain.port.in;

/**
 * Driving port (inbound) - defines the use case for deleting a book.
 */
public interface DeleteBookUseCase {

    boolean deleteBook(Long id);
}
