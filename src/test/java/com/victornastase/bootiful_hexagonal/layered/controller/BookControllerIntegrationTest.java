package com.victornastase.bootiful_hexagonal.layered.controller;

import com.victornastase.bootiful_hexagonal.layered.model.Book;
import com.victornastase.bootiful_hexagonal.layered.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration test for 3-layered architecture REST API.
 */
@SpringBootTest
@AutoConfigureMockMvc
class BookControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookRepository bookRepository;

    @BeforeEach
    void setUp() {
        bookRepository.deleteAll();
    }

    @Test
    void createBook_shouldReturn201AndCreatedBook() throws Exception {
        String requestJson = """
                {
                    "title": "Clean Code",
                    "author": "Robert Martin",
                    "isbn": "978-0132350884",
                    "publishedYear": 2008
                }
                """;

        mockMvc.perform(post("/api/layered/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Clean Code"))
                .andExpect(jsonPath("$.author").value("Robert Martin"));
    }

    @Test
    void getAllBooks_shouldReturnAllBooks() throws Exception {
        bookRepository.save(new Book("Book 1", "Author 1", "ISBN-1", 2020));
        bookRepository.save(new Book("Book 2", "Author 2", "ISBN-2", 2021));

        mockMvc.perform(get("/api/layered/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Book 1"))
                .andExpect(jsonPath("$[1].title").value("Book 2"));
    }

    @Test
    void getBookById_whenExists_shouldReturnBook() throws Exception {
        Book saved = bookRepository.save(new Book("Clean Code", "Robert Martin", "978-0132350884", 2008));

        mockMvc.perform(get("/api/layered/books/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Clean Code"));
    }

    @Test
    void getBookById_whenNotExists_shouldReturn404() throws Exception {
        mockMvc.perform(get("/api/layered/books/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateBook_whenExists_shouldReturnUpdatedBook() throws Exception {
        Book saved = bookRepository.save(new Book("Old Title", "Old Author", "OLD-ISBN", 2000));
        String updateJson = """
                {
                    "title": "New Title",
                    "author": "New Author",
                    "isbn": "NEW-ISBN",
                    "publishedYear": 2024
                }
                """;

        mockMvc.perform(put("/api/layered/books/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New Title"));
    }

    @Test
    void deleteBook_whenExists_shouldReturn204() throws Exception {
        Book saved = bookRepository.save(new Book("Book to delete", "Author", "ISBN", 2020));

        mockMvc.perform(delete("/api/layered/books/{id}", saved.getId()))
                .andExpect(status().isNoContent());

        assertThat(bookRepository.findById(saved.getId())).isEmpty();
    }
}
