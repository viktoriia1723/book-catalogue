package com.catalogue;

public class BookNotFoundException extends Exception {
    public BookNotFoundException(String title) {
        super("Книгу з назвою \"" + title + "\" не знайдено в каталозі.");
    }
}