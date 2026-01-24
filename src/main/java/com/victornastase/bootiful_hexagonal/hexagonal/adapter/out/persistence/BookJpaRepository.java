package com.victornastase.bootiful_hexagonal.hexagonal.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository - infrastructure detail.
 */
public interface BookJpaRepository extends JpaRepository<BookJpaEntity, Long> {
}
