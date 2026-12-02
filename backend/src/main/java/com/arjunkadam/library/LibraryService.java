package com.arjunkadam.library;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LibraryService {

    private final BookRepository repository;

    public LibraryService(BookRepository repository) {
        this.repository = repository;
    }

    public Book add(String title, String author) {
        return repository.save(new Book(title, author));
    }

    @Transactional(readOnly = true)
    public List<Book> allBooks() {
        return repository.findAll(Sort.by("id"));
    }

    public Book borrow(Long id) {
        Book book = find(id);
        book.borrow();
        return book;
    }

    public Book giveBack(Long id) {
        Book book = find(id);
        book.giveBack();
        return book;
    }

    private Book find(Long id) {
        return repository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    }
}
