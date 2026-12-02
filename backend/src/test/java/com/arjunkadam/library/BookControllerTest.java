package com.arjunkadam.library;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BookControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private BookRepository repository;

    @BeforeEach
    void emptyTheLibrary() {
        repository.deleteAll();
    }

    @Test
    void addsABook() throws Exception {
        mvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Clean Code", "author": "Robert C. Martin"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Clean Code"))
                .andExpect(jsonPath("$.author").value("Robert C. Martin"))
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    void rejectsABookWithoutATitle() throws Exception {
        mvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "", "author": "Robert C. Martin"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listsAllBooks() throws Exception {
        repository.save(new Book("Clean Code", "Robert C. Martin"));
        repository.save(new Book("Refactoring", "Martin Fowler"));

        mvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title").value("Clean Code"))
                .andExpect(jsonPath("$[1].title").value("Refactoring"));
    }

    @Test
    void borrowsAnAvailableBook() throws Exception {
        Book book = repository.save(new Book("Clean Code", "Robert C. Martin"));

        mvc.perform(post("/api/books/{id}/borrow", book.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false));
    }

    @Test
    void refusesToBorrowABookThatIsAlreadyOut() throws Exception {
        Book book = new Book("Clean Code", "Robert C. Martin");
        book.borrow();
        Book saved = repository.save(book);

        mvc.perform(post("/api/books/{id}/borrow", saved.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("This book is already borrowed"));
    }

    @Test
    void reportsAnUnknownBookAsNotFound() throws Exception {
        mvc.perform(post("/api/books/{id}/borrow", 999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Book 999 not found"));
    }

    @Test
    void returnsABorrowedBook() throws Exception {
        Book book = new Book("Clean Code", "Robert C. Martin");
        book.borrow();
        Book saved = repository.save(book);

        mvc.perform(post("/api/books/{id}/return", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    void refusesToReturnABookThatIsNotOut() throws Exception {
        Book book = repository.save(new Book("Clean Code", "Robert C. Martin"));

        mvc.perform(post("/api/books/{id}/return", book.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("This book is not borrowed"));
    }
}
