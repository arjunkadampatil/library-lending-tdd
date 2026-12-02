package com.arjunkadam.library;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookRepository repository;

    public BookController(BookRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<BookResponse> list() {
        return repository.findAll(Sort.by("id")).stream()
                .map(BookResponse::from)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse add(@Valid @RequestBody CreateBookRequest request) {
        Book book = repository.save(new Book(request.title(), request.author()));
        return BookResponse.from(book);
    }

    @PostMapping("/{id}/borrow")
    public BookResponse borrow(@PathVariable("id") Long id) {
        Book book = repository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
        book.borrow();
        return BookResponse.from(repository.save(book));
    }

    @PostMapping("/{id}/return")
    public BookResponse giveBack(@PathVariable("id") Long id) {
        Book book = repository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
        book.giveBack();
        return BookResponse.from(repository.save(book));
    }
}
