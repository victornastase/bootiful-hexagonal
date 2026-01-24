package com.victornastase.bootiful_hexagonal.hexagonal;

import com.victornastase.bootiful_hexagonal.hexagonal.domain.BookService;
import com.victornastase.bootiful_hexagonal.hexagonal.domain.port.out.BookRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring configuration for the hexagonal architecture.
 * This is where we wire the domain service to its ports.
 * The domain layer itself remains framework-agnostic.
 *
 * BookService implements all use case interfaces (CreateBookUseCase, GetBookUseCase, etc.),
 * so Spring can inject it wherever those interfaces are required.
 */
@Configuration
public class HexagonalConfiguration {

    @Bean
    public BookService hexagonalBookService(BookRepository bookRepository) {
        return new BookService(bookRepository);
    }
}
