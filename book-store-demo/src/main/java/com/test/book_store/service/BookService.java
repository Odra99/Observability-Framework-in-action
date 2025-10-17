package com.test.book_store.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.test.book_store.model.Book;

@Service
public class BookService {

    private final RestTemplate libraryMS;

    private static final String LIBRARY_MS_URL = "http://observability-stack-library-app-1:8080/books";

    public BookService(RestTemplate libraryMS) {
        this.libraryMS = libraryMS;
    }

    public List<Book> getAllBooks() {
        List<Book> books = libraryMS.getForObject(LIBRARY_MS_URL, List.class);
        if (books == null || books.isEmpty()) {
            throw new NoSuchElementException("No books found");
        }
        return books;
    }

    public Book getBookById(Long id) {
        Book books = libraryMS.getForObject(LIBRARY_MS_URL+"/{id}", Book.class,id);
        if (books == null ) {
            throw new NoSuchElementException("Book not found");
        }
        return books;
    }

}
