package com.victornastase.bootiful_hexagonal.hexagonal.domain;

import com.victornastase.bootiful_hexagonal.hexagonal.domain.model.Book;
import com.victornastase.bootiful_hexagonal.hexagonal.domain.port.in.CreateBookUseCase.CreateBookCommand;
import com.victornastase.bootiful_hexagonal.hexagonal.domain.port.in.UpdateBookUseCase.UpdateBookCommand;
import com.victornastase.bootiful_hexagonal.hexagonal.domain.port.out.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit test for hexagonal BookService.
 * Notice: We use a simple in-memory implementation of the port interface.
 * No mocking framework required! The domain is fully testable in isolation.
 */
class BookServiceTest {

    private BookService bookService;
    private InMemoryBookRepository bookRepository;

    @BeforeEach
    void setUp() {
        bookRepository = new InMemoryBookRepository();
        bookService = new BookService(bookRepository);
    }

    @Test
    void createBook_shouldSaveAndReturnBook() {
        CreateBookCommand command = new CreateBookCommand(
                "Clean Code", "Robert Martin", "978-0132350884", 2008
        );

        Book result = bookService.createBook(command);

        assertThat(result.getId()).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Clean Code");
        assertThat(result.getAuthor()).isEqualTo("Robert Martin");
        assertThat(bookRepository.findAll()).hasSize(1);
    }

    @Test
    void getAllBooks_shouldReturnAllBooks() {
        bookService.createBook(new CreateBookCommand("Book 1", "Author 1", "ISBN-1", 2020));
        bookService.createBook(new CreateBookCommand("Book 2", "Author 2", "ISBN-2", 2021));

        List<Book> books = bookService.getAllBooks();

        assertThat(books).hasSize(2);
        assertThat(books.get(0).getTitle()).isEqualTo("Book 1");
        assertThat(books.get(1).getTitle()).isEqualTo("Book 2");
    }

    @Test
    void getBookById_whenExists_shouldReturnBook() {
        Book created = bookService.createBook(
                new CreateBookCommand("Clean Code", "Robert Martin", "978-0132350884", 2008)
        );

        Optional<Book> result = bookService.getBookById(created.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("Clean Code");
    }

    @Test
    void getBookById_whenNotExists_shouldReturnEmpty() {
        Optional<Book> result = bookService.getBookById(99L);

        assertThat(result).isEmpty();
    }

    @Test
    void updateBook_whenExists_shouldUpdateAndReturn() {
        Book created = bookService.createBook(
                new CreateBookCommand("Old Title", "Old Author", "OLD-ISBN", 2000)
        );
        UpdateBookCommand command = new UpdateBookCommand(
                "New Title", "New Author", "NEW-ISBN", 2024
        );

        Optional<Book> result = bookService.updateBook(created.getId(), command);

        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("New Title");
        assertThat(result.get().getAuthor()).isEqualTo("New Author");
    }

    @Test
    void updateBook_whenNotExists_shouldReturnEmpty() {
        UpdateBookCommand command = new UpdateBookCommand(
                "New Title", "New Author", "NEW-ISBN", 2024
        );

        Optional<Book> result = bookService.updateBook(99L, command);

        assertThat(result).isEmpty();
    }

    @Test
    void deleteBook_whenExists_shouldReturnTrue() {
        Book created = bookService.createBook(
                new CreateBookCommand("Book", "Author", "ISBN", 2020)
        );

        boolean result = bookService.deleteBook(created.getId());

        assertThat(result).isTrue();
        assertThat(bookRepository.findById(created.getId())).isEmpty();
    }

    @Test
    void deleteBook_whenNotExists_shouldReturnFalse() {
        boolean result = bookService.deleteBook(99L);

        assertThat(result).isFalse();
    }

    /**
     * Simple in-memory implementation of BookRepository port.
     * This demonstrates the power of hexagonal architecture:
     * we can test the domain without any infrastructure.
     */
    private static class InMemoryBookRepository implements BookRepository {
        private final List<Book> books = new ArrayList<>();
        private final AtomicLong idGenerator = new AtomicLong(1);

        @Override
        public Book save(Book book) {
            if (book.getId() == null) {
                Book newBook = book.withId(idGenerator.getAndIncrement());
                books.add(newBook);
                return newBook;
            } else {
                books.removeIf(b -> b.getId().equals(book.getId()));
                books.add(book);
                return book;
            }
        }

        @Override
        public Optional<Book> findById(Long id) {
            return books.stream()
                    .filter(b -> b.getId().equals(id))
                    .findFirst();
        }

        @Override
        public List<Book> findAll() {
            return new ArrayList<>(books);
        }

        @Override
        public void deleteById(Long id) {
            books.removeIf(b -> b.getId().equals(id));
        }

        @Override
        public boolean existsById(Long id) {
            return books.stream().anyMatch(b -> b.getId().equals(id));
        }
    }
}
