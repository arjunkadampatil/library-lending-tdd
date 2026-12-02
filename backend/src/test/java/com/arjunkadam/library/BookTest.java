package com.arjunkadam.library;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookTest {

    private final Book book = new Book("Clean Code", "Robert C. Martin");

    @Test
    void aNewBookIsAvailable() {
        assertTrue(book.isAvailable());
    }

    @Test
    void borrowingABookMakesItUnavailable() {
        book.borrow();
        assertFalse(book.isAvailable());
    }

    @Test
    void aBorrowedBookCannotBeBorrowedAgain() {
        book.borrow();
        assertThrows(BookAlreadyBorrowedException.class, book::borrow);
    }

    @Test
    void returningABookMakesItAvailableAgain() {
        book.borrow();
        book.giveBack();
        assertTrue(book.isAvailable());
    }

    @Test
    void aBookThatIsNotBorrowedCannotBeGivenBack() {
        assertThrows(BookNotBorrowedException.class, book::giveBack);
    }
}
