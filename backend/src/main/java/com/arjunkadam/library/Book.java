package com.arjunkadam.library;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String author;
    private boolean borrowed;

    protected Book() {
        // required by JPA
    }

    public Book(String title, String author) {
        this.title = title;
        this.author = author;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public boolean isAvailable() {
        return !borrowed;
    }

    public void borrow() {
        if (borrowed) {
            throw new BookAlreadyBorrowedException();
        }
        borrowed = true;
    }

    public void giveBack() {
        if (!borrowed) {
            throw new BookNotBorrowedException();
        }
        borrowed = false;
    }
}
