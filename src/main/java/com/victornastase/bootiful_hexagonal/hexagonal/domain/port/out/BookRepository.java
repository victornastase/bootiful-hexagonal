package com.victornastase.bootiful_hexagonal.hexagonal.domain.port.out;

import com.victornastase.bootiful_hexagonal.hexagonal.domain.model.Book;

import java.util.List;
import java.util.Optional;

/**
 * Driven port (outbound) - defines the persistence operations needed by the domain.
 * This interface is defined in the domain and implemented by infrastructure adapters.
 */
public interface BookRepository {

    Book save(Book book);

    Optional<Book> findById(Long id);

    List<Book> findAll();

    void deleteById(Long id);

    boolean existsById(Long id);
}
