package com.arjunkadam.library;

public class BookAlreadyBorrowedException extends RuntimeException {

    public BookAlreadyBorrowedException() {
        super("This book is already borrowed");
    }
}
