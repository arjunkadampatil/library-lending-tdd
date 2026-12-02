package com.arjunkadam.library;

public class Book {

    private String title;
    private String author;
    private boolean borrowed;

    public Book(String title, String author) {
        this.title = title;
        this.author = author;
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
