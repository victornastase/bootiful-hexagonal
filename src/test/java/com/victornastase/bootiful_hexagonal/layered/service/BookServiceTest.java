package com.victornastase.bootiful_hexagonal.layered.service;

import com.victornastase.bootiful_hexagonal.layered.dto.BookRequest;
import com.victornastase.bootiful_hexagonal.layered.dto.BookResponse;
import com.victornastase.bootiful_hexagonal.layered.model.Book;
import com.victornastase.bootiful_hexagonal.layered.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit test for 3-layered BookService.
 * Notice: We must use Mockito to mock the JPA repository.
 * This couples our tests to the mocking framework.
 */
@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    private BookService bookService;

    @BeforeEach
    void setUp() {
        bookService = new BookService(bookRepository);
    }

    @Test
    void createBook_shouldSaveAndReturnBook() {
        BookRequest request = new BookRequest("Clean Code", "Robert Martin", "978-0132350884", 2008);
        Book savedBook = new Book("Clean Code", "Robert Martin", "978-0132350884", 2008);
        savedBook.setId(1L);

        when(bookRepository.save(any(Book.class))).thenReturn(savedBook);

        BookResponse response = bookService.createBook(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.title()).isEqualTo("Clean Code");
        assertThat(response.author()).isEqualTo("Robert Martin");
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void getAllBooks_shouldReturnAllBooks() {
        Book book1 = new Book("Book 1", "Author 1", "ISBN-1", 2020);
        book1.setId(1L);
        Book book2 = new Book("Book 2", "Author 2", "ISBN-2", 2021);
        book2.setId(2L);

        when(bookRepository.findAll()).thenReturn(List.of(book1, book2));

        List<BookResponse> books = bookService.getAllBooks();

        assertThat(books).hasSize(2);
        assertThat(books.get(0).title()).isEqualTo("Book 1");
        assertThat(books.get(1).title()).isEqualTo("Book 2");
    }

    @Test
    void getBookById_whenExists_shouldReturnBook() {
        Book book = new Book("Clean Code", "Robert Martin", "978-0132350884", 2008);
        book.setId(1L);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        BookResponse response = bookService.getBookById(1L);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.title()).isEqualTo("Clean Code");
    }

    @Test
    void getBookById_whenNotExists_shouldThrowException() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.getBookById(99L))
                .isInstanceOf(BookService.BookNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void updateBook_whenExists_shouldUpdateAndReturn() {
        Book existing = new Book("Old Title", "Old Author", "OLD-ISBN", 2000);
        existing.setId(1L);
        BookRequest request = new BookRequest("New Title", "New Author", "NEW-ISBN", 2024);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        BookResponse response = bookService.updateBook(1L, request);

        assertThat(response.title()).isEqualTo("New Title");
        assertThat(response.author()).isEqualTo("New Author");
    }

    @Test
    void deleteBook_whenExists_shouldDelete() {
        when(bookRepository.existsById(1L)).thenReturn(true);

        bookService.deleteBook(1L);

        verify(bookRepository).deleteById(1L);
    }

    @Test
    void deleteBook_whenNotExists_shouldThrowException() {
        when(bookRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> bookService.deleteBook(99L))
                .isInstanceOf(BookService.BookNotFoundException.class);
    }
}
