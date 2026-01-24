package com.victornastase.bootiful_hexagonal.layered.repository;

import com.victornastase.bootiful_hexagonal.layered.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
}
