package com.victornastase.bootiful_hexagonal.hexagonal.adapter.in.web;

import com.victornastase.bootiful_hexagonal.hexagonal.domain.model.Book;
import com.victornastase.bootiful_hexagonal.hexagonal.domain.port.in.CreateBookUseCase;
import com.victornastase.bootiful_hexagonal.hexagonal.domain.port.in.DeleteBookUseCase;
import com.victornastase.bootiful_hexagonal.hexagonal.domain.port.in.GetBookUseCase;
import com.victornastase.bootiful_hexagonal.hexagonal.domain.port.in.UpdateBookUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Driving adapter - REST controller that uses the domain's use case ports.
 * Notice how it depends on interfaces (ports), not implementations.
 */
@RestController("hexagonalBookController")
@RequestMapping("/api/hexagonal/books")
public class BookController {

    private final CreateBookUseCase createBookUseCase;
    private final GetBookUseCase getBookUseCase;
    private final UpdateBookUseCase updateBookUseCase;
    private final DeleteBookUseCase deleteBookUseCase;

    public BookController(
            CreateBookUseCase createBookUseCase,
            GetBookUseCase getBookUseCase,
            UpdateBookUseCase updateBookUseCase,
            DeleteBookUseCase deleteBookUseCase) {
        this.createBookUseCase = createBookUseCase;
        this.getBookUseCase = getBookUseCase;
        this.updateBookUseCase = updateBookUseCase;
        this.deleteBookUseCase = deleteBookUseCase;
    }

    @PostMapping
    public ResponseEntity<BookResponse> createBook(@RequestBody BookRequest request) {
        CreateBookUseCase.CreateBookCommand command = new CreateBookUseCase.CreateBookCommand(
                request.title(),
                request.author(),
                request.isbn(),
                request.publishedYear()
        );
        Book book = createBookUseCase.createBook(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(book));
    }

    @GetMapping
    public ResponseEntity<List<BookResponse>> getAllBooks() {
        List<BookResponse> books = getBookUseCase.getAllBooks()
                .stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(books);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookResponse> getBookById(@PathVariable Long id) {
        return getBookUseCase.getBookById(id)
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookResponse> updateBook(
            @PathVariable Long id,
            @RequestBody BookRequest request) {
        UpdateBookUseCase.UpdateBookCommand command = new UpdateBookUseCase.UpdateBookCommand(
                request.title(),
                request.author(),
                request.isbn(),
                request.publishedYear()
        );
        return updateBookUseCase.updateBook(id, command)
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        if (deleteBookUseCase.deleteBook(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getPublishedYear()
        );
    }
}
