package com.arjunkadam.library;

import java.util.List;

import jakarta.validation.Valid;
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

    private final LibraryService library;

    public BookController(LibraryService library) {
        this.library = library;
    }

    @GetMapping
    public List<BookResponse> list() {
        return library.allBooks().stream()
                .map(BookResponse::from)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse add(@Valid @RequestBody CreateBookRequest request) {
        return BookResponse.from(library.add(request.title(), request.author()));
    }

    @PostMapping("/{id}/borrow")
    public BookResponse borrow(@PathVariable("id") Long id) {
        return BookResponse.from(library.borrow(id));
    }

    @PostMapping("/{id}/return")
    public BookResponse giveBack(@PathVariable("id") Long id) {
        return BookResponse.from(library.giveBack(id));
    }
}
