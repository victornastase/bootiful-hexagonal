package com.victornastase.bootiful_hexagonal.hexagonal.adapter.out.persistence;

import com.victornastase.bootiful_hexagonal.hexagonal.domain.model.Book;
import com.victornastase.bootiful_hexagonal.hexagonal.domain.port.out.BookRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Driven adapter - implements the domain's BookRepository port using JPA.
 * This adapter translates between domain model and JPA entity.
 */
@Component
public class BookJpaAdapter implements BookRepository {

    private final BookJpaRepository jpaRepository;

    public BookJpaAdapter(BookJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Book save(Book book) {
        BookJpaEntity entity = toEntity(book);
        BookJpaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Book> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Book> findAll() {
        return jpaRepository.findAll()
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }

    private BookJpaEntity toEntity(Book book) {
        return new BookJpaEntity(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getPublishedYear()
        );
    }

    private Book toDomain(BookJpaEntity entity) {
        return new Book(
                entity.getId(),
                entity.getTitle(),
                entity.getAuthor(),
                entity.getIsbn(),
                entity.getPublishedYear()
        );
    }
}
