package com.arjunkadam.library;

public class BookNotBorrowedException extends RuntimeException {

    public BookNotBorrowedException() {
        super("This book is not borrowed");
    }
}
